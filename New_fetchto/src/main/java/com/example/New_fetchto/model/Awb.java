package com.example.New_fetchto.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "awbs")
public class Awb {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Orders order;

    @ManyToOne
    @JoinColumn(name = "seller_id")
    private Seller seller;

    @Column(name = "courier_name")
    private String courierName;

    @Column(name = "woo_order_id")
    private Long wooOrderId;

    @Column(name = "tracking_number")
    private String trackingNumber;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "awb", fetch = FetchType.LAZY)
    private List<Email> emailLogs;
}