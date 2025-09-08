package com.example.New_fetchto.dto;

import com.example.New_fetchto.model.Orders;
import lombok.Data;

@Data
public class OrderResponse {
    private Long orderId;
    private Long wooOrderId;
    private String buyerName;
    private Orders.OrderStatus status;
    private String trackingNumber; // From AWB if available
    private String buyerEmail;
    private String phoneNumber;
    private Double totalPrice;
}