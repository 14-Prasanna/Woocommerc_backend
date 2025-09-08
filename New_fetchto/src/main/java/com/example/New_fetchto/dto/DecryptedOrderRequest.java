package com.example.New_fetchto.dto;

import lombok.Data;

import java.util.List;

@Data
public class DecryptedOrderRequest {
    private List<ProductDTO> products;
    private Double totalPrice;
    private String shippingAddress;
    private String phoneNumber;
    private String buyerName;
    private String buyerEmail;
    private String wooOrderId;
    private Double weight;
    private String pincode;
    private String nearbyLocation;
    private String parcel_type;
    private String webhookUrl;
}