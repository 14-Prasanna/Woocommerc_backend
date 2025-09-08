package com.example.New_courier_office.dto;

import lombok.Data;

@Data
public class OrderFrontendResponse {
    private String trackingNumber;
    private String productDetails;
    private String shippingAddress;
    private String nearbyLocation;
    private String status;
    private String oldStatus;
    private String buyerName;
    private String buyerPhone;
    private String buyerEmail;
    private Long OrderId;
}