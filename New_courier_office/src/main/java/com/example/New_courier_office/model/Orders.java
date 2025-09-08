package com.example.New_courier_office.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "orders")
public class Orders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "woo_order_id")
    private Long woo_order_id;


    @Column(name = "product_details")
    private String productDetails;

    @Column(name = "total_price")
    private Double totalPrice;

    @Column(name = "shipping_address")
    private String shippingAddress;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "buyer_name")
    private String buyerName;

    @Column(name = "buyer_email")
    private String buyerEmail;

    @Column(name = "pincode")
    private String pincode;

    @Column(name = "nearby_location")
    private String nearbyLocation;

    private Double weight;

    @Column(name = "parcel_type")
    private String parcelType;

    @Column(name = "order_date")
    private LocalDateTime orderDate;

}