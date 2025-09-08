package com.example.New_fetchto.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "sellers")
public class Seller {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String company_name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "secret_key", nullable = false)
    private String secretKey;

    private String hmac_key;

    private String company_register_url;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "seller", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Orders> orders;

    @OneToMany(mappedBy = "seller", fetch = FetchType.LAZY)
    private List<Awb> awbs;

    @OneToMany(mappedBy = "seller", fetch = FetchType.LAZY)
    private List<Email> emailLogs;

    @Column(name = "webhook_url")
    private String webhook_url;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}