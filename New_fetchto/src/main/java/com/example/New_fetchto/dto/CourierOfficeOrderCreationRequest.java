package com.example.New_fetchto.dto;


import lombok.Data;


import java.text.DecimalFormat;
import java.time.LocalDateTime;

@Data
public class CourierOfficeOrderCreationRequest {

    private Long wooOrderId;
    private String productDetails;
    private Double totalPrice;
    private String shippingAddress;
    private String PhoneNumber;
    private String BuyerName;
    private String BuyerEmail;
    private String Pincode;
    private String NearbyLocation;
    private Double Weight;
    private String ParcelType;
    private String OrderDate;
    private LocalDateTime OrderStatus;
    private String Status;

}
