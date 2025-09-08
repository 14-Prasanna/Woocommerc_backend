package com.example.New_fetchto.service;

import com.example.New_fetchto.dto.*;
import com.example.New_fetchto.model.Awb;
import com.example.New_fetchto.model.Orders;
import com.example.New_fetchto.model.Seller;
import com.example.New_fetchto.repository.AwbRepository;
import com.example.New_fetchto.repository.OrderRepository;
import com.example.New_fetchto.repository.SellerRepository;
import com.example.New_fetchto.util.AESUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final SellerRepository sellerRepository;
    private final AwbRepository awbRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final WebClient webClient; // Injected via constructor

    public String createOrder(Long sellerId, OrderRequest request) throws Exception {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new IllegalArgumentException("Seller not found"));

        byte[] secretKeyBytes = Base64.getDecoder().decode(seller.getSecretKey());
        byte[] hmacKeyBytes = Base64.getDecoder().decode(seller.getHmac_key());

        SecretKey secretKey = new SecretKeySpec(secretKeyBytes, "AES");

        System.out.println("Received Payload - IV: " + request.getIv());
        System.out.println("Received Payload - Ciphertext: " + request.getCiphertext());
        System.out.println("Received Payload - HMAC Signature: " + request.getHmacSignature());

        String calculatedHmac = AESUtil.calculateHmac(hmacKeyBytes, request.getIv(), request.getCiphertext());

        if (!AESUtil.secureCompare(calculatedHmac, request.getHmacSignature())) {
            System.out.println("HMAC Mismatch - Calculated: " + calculatedHmac + ", Received: " + request.getHmacSignature());
            throw new SecurityException("HMAC verification failed");
        }

        String decryptedJson = AESUtil.decryptCombined(request.getIv(), request.getCiphertext(), secretKey);
        System.out.println("Decrypted JSON: " + decryptedJson);

        DecryptedOrderRequest decrypted = objectMapper.readValue(decryptedJson, DecryptedOrderRequest.class);
        Orders order = new Orders();
        order.setSeller(seller);
        order.setWooOrderId(Long.parseLong(decrypted.getWooOrderId()));
        order.setProductDetails(objectMapper.writeValueAsString(decrypted.getProducts()));
        order.setTotalPrice(decrypted.getTotalPrice());
        order.setShippingAddress(decrypted.getShippingAddress());
        order.setPhoneNumber(decrypted.getPhoneNumber());
        order.setBuyerName(decrypted.getBuyerName());
        order.setBuyerEmail(decrypted.getBuyerEmail());
        order.setPincode(decrypted.getPincode());
        order.setNearbyLocation(decrypted.getNearbyLocation());
        order.setWeight(decrypted.getWeight());
        order.setParcelType(decrypted.getParcel_type());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(Orders.OrderStatus.valueOf("PROCESSING"));

        orderRepository.save(order);
        System.out.println("Order created successfully");

        Awb awb = new Awb();
        awb.setWooOrderId(order.getWooOrderId());
        awb.setOrder(order);
        awb.setSeller(order.getSeller());
        awbRepository.save(awb);
        System.out.println("Awb created successfully");

        return "Order and AWB created successfully";
    }

    public String updateCourier(Long sellerId, Long orderId, CourierNameUpdate courierNameUpdate) {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new IllegalArgumentException("Seller not found"));

        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));

        Awb awb = order.getAwbs().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No AWB found for order ID: " + orderId));

        String courierName = courierNameUpdate.getCourierName();
        awb.setCourierName(courierName);

        if ("DTDC".equals(courierName) && awb.getTrackingNumber() == null) {
            // Prepare request for Spring Boot B
            CourierOfficeOrderCreationRequest createOrderRequest = new CourierOfficeOrderCreationRequest();
            createOrderRequest.setWooOrderId(order.getWooOrderId());
            createOrderRequest.setProductDetails(order.getProductDetails());
            createOrderRequest.setTotalPrice(order.getTotalPrice());
            createOrderRequest.setShippingAddress(order.getShippingAddress());
            createOrderRequest.setPhoneNumber(order.getPhoneNumber());
            createOrderRequest.setBuyerName(order.getBuyerName());
            createOrderRequest.setBuyerEmail(order.getBuyerEmail());
            createOrderRequest.setPincode(order.getPincode());
            createOrderRequest.setNearbyLocation(order.getNearbyLocation());
            createOrderRequest.setWeight(order.getWeight());
            createOrderRequest.setParcelType(order.getParcelType());
            createOrderRequest.setOrderDate(order.getOrderDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            createOrderRequest.setStatus(order.getStatus().name());

            // Send to Spring Boot B using WebClient
            CourierOfficeOrderCreationResponse response = webClient.post()
                    .uri("/orders/create")
                    .bodyValue(createOrderRequest)
                    .retrieve()
                    .onStatus(httpStatus -> httpStatus.is3xxRedirection(), clientResponse -> {
                        System.out.println("Redirect detected: " + clientResponse.statusCode());
                        return clientResponse.createException().flatMap(Mono::error);
                    })
                    .bodyToMono(CourierOfficeOrderCreationResponse.class)
                    .block();

            String trackingNumber = response != null ? response.getTrackingNumber() : null;
            if (trackingNumber != null) {
                awb.setTrackingNumber(trackingNumber);
                awbRepository.save(awb);
                return "Courier updated successfully. Tracking Number: " + trackingNumber;
            } else {
                return "Courier updated, but tracking number generation failed.";
            }
        } else if (courierNameUpdate.getTrackingNumber() != null) {
            awb.setTrackingNumber(courierNameUpdate.getTrackingNumber());
            awbRepository.save(awb);
            return "Courier and tracking number updated successfully.";
        } else {
            awbRepository.save(awb);
            return "Courier updated successfully.";
        }
    }

    public List<OrderResponse> getOrders(Long sellerId) {
        List<Orders> orders = orderRepository.findBySeller_Id(sellerId);
        return orders.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private OrderResponse mapToResponse(Orders order) {
        OrderResponse response = new OrderResponse();
        response.setOrderId(order.getId());
        response.setWooOrderId(order.getWooOrderId());
        response.setBuyerName(order.getBuyerName());
        response.setStatus(order.getStatus());
        response.setTrackingNumber(order.getAwbs().isEmpty() ? null : order.getAwbs().get(0).getTrackingNumber());
        response.setBuyerEmail(order.getBuyerEmail());
        response.setPhoneNumber(order.getPhoneNumber());
        response.setTotalPrice(order.getTotalPrice());
        return response;
    }

    public OrderDetailsResponse getOrderDetails(Long sellerId, Long orderId) {
        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        OrderDetailsResponse response = new OrderDetailsResponse();
        response.setOrderId(order.getId());
        response.setWooOrderId(order.getWooOrderId());
        response.setBuyerName(order.getBuyerName());
        response.setStatus(order.getStatus());
        response.setTrackingNumber(order.getAwbs().isEmpty() ? null : order.getAwbs().get(0).getTrackingNumber());
        response.setBuyerEmail(order.getBuyerEmail());
        response.setPhoneNumber(order.getPhoneNumber());
        response.setTotalPrice(order.getTotalPrice());
        response.setShippingAddress(order.getShippingAddress());
        response.setOrderDate(order.getOrderDate());

        try {
            List<ProductDTO> products = objectMapper.readValue(order.getProductDetails(), new TypeReference<List<ProductDTO>>() {});
            response.setProducts(products);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse product details", e);
        }

        return response;
    }
}