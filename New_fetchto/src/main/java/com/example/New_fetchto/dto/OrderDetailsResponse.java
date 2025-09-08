package com.example.New_fetchto.dto;

import com.example.New_fetchto.model.Orders;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDetailsResponse {
    private Long orderId;
    private Long wooOrderId;
    private String buyerName;
    private Orders.OrderStatus status;
    private String trackingNumber;
    private String buyerEmail;
    private String phoneNumber;
    private Double totalPrice;
    private List<ProductDTO> products;
    private String shippingAddress;
    private LocalDateTime orderDate;
}