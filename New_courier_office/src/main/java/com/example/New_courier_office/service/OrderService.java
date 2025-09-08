package com.example.New_courier_office.service;

import com.example.New_courier_office.dto.OrderFrontendResponse;
import com.example.New_courier_office.dto.OrderRequest;
import com.example.New_courier_office.dto.OrderResponse;
import com.example.New_courier_office.model.Orders;
import com.example.New_courier_office.model.Tracking;
import com.example.New_courier_office.repository.OrderRepository;
import com.example.New_courier_office.repository.TrackingRepository;
import jakarta.persistence.criteria.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private TrackingRepository trackingRepository;

    @Autowired
    private StatusPublisher statusPublisher;


    private static final List<String> STATUS_SEQUENCE = Arrays.asList(
            "PROCESSING",
            "SHIPPED",
            "TRAVELLING_TO_NEARBY_LOCATION",
            "DELIVERED",
            "CANCELLED"
    );


    public OrderResponse createOrder(OrderRequest request) {
        Orders order = new Orders();
        order.setWoo_order_id(request.getWooOrderId());
        order.setProductDetails(request.getProductDetails());
        order.setTotalPrice(request.getTotalPrice());
        order.setShippingAddress(request.getShippingAddress());
        order.setPhoneNumber(request.getPhoneNumber());
        order.setBuyerName(request.getBuyerName());
        order.setBuyerEmail(request.getBuyerEmail());
        order.setPincode(request.getPincode());
        order.setNearbyLocation(request.getNearbyLocation());
        order.setWeight(request.getWeight());
        order.setParcelType(request.getParcelType());
        order.setOrderDate(LocalDateTime.parse(request.getOrderDate()));

        Orders savedOrder = (Orders) orderRepository.save(order);

        // Generate a unique tracking number (e.g., AWB-XXXXXX)
        String trackingNumber = generateTrackingNumber();

        // Create tracking entry
        Tracking tracking = new Tracking();
        tracking.setAwbTrackingId(trackingNumber);
        tracking.setOldStatus(null);
        tracking.setOrder(savedOrder);
        tracking.setStatus(request.getStatus()); // Match the order status
        tracking.setTimestamp(LocalDateTime.now());

        trackingRepository.save(tracking);

        OrderResponse response = new OrderResponse();
        response.setTrackingNumber(trackingNumber);
        return response;
    }

    public List<OrderFrontendResponse> getAllOrders() {
        List<Orders> orders = orderRepository.findAll();
        return orders.stream().map(this::mapToFrontendResponse).collect(Collectors.toList());
    }

    private OrderFrontendResponse mapToFrontendResponse(Orders order) {
        OrderFrontendResponse response = new OrderFrontendResponse();

        Tracking tracking = trackingRepository.findByOrderId(order.getId());

        response.setBuyerEmail(order.getBuyerEmail());
        response.setBuyerName(order.getBuyerName());
        response.setOrderId(order.getId());
        response.setProductDetails(order.getProductDetails());
        response.setShippingAddress(order.getShippingAddress());
        response.setNearbyLocation(order.getNearbyLocation());

        // Handle null tracking
        if (tracking != null) {
            response.setTrackingNumber(tracking.getAwbTrackingId());
            response.setStatus(tracking.getStatus());
            response.setOldStatus(tracking.getOldStatus());
        } else {
            response.setTrackingNumber(null);
            response.setStatus("PROCESSING");
            response.setOldStatus(null); // Or "N/A"
        }

        return response;
    }
    private String generateTrackingNumber() {
        // Simple generation logic; can be enhanced for uniqueness (e.g., using UUID or sequence)
        Random random = new Random();
        return String.format("AWB-%06d", random.nextInt(1000000));
    }
    public Tracking updateTrackingStatus(String awbTrackingId, String newStatus) {
        log.debug("Updating status for AWB: {} to {}", awbTrackingId, newStatus);
        Tracking tracking = trackingRepository.findByAwbTrackingId(awbTrackingId);
        if (tracking == null) {
            log.error("Tracking not found for AWB: {}", awbTrackingId);
            throw new IllegalArgumentException("Tracking not found for AWB: " + awbTrackingId);
        }

        String currentStatus = tracking.getStatus();
        if (!isValidStatusTransition(currentStatus, newStatus)) {
            log.error("Invalid status transition from {} to {}", currentStatus, newStatus);
            throw new IllegalArgumentException("Invalid status transition from " + currentStatus + " to " + newStatus);
        }


        tracking.setStatus(newStatus);
        tracking.setTimestamp(LocalDateTime.now());
        Tracking updatedTracking = trackingRepository.save(tracking);
        log.info("Updated tracking for AWB: {}, new status: {}, old status: {}",
                awbTrackingId, newStatus, updatedTracking.getOldStatus());

        // Publish status update to RabbitMQ
        Orders order = tracking.getOrder();
        statusPublisher.sendStatusUpdate(String.valueOf(order.getWoo_order_id()),
                newStatus,
                awbTrackingId);
        log.debug("Published status update for AWB: {}", awbTrackingId);

        return updatedTracking;
    }

    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        if (currentStatus == null || newStatus == null) {
            return false;
        }
        if ("CANCELLED".equals(newStatus)) {
            return !currentStatus.equals("CANCELLED"); // Allow cancellation unless already cancelled
        }
        int currentIndex = STATUS_SEQUENCE.indexOf(currentStatus);
        int newIndex = STATUS_SEQUENCE.indexOf(newStatus);
        return newIndex == currentIndex + 1; // Allow only sequential transitions
    }


}