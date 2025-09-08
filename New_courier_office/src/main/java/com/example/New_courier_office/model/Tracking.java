package com.example.New_courier_office.model;

import jakarta.persistence.*;
import jakarta.persistence.criteria.Order;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "tracking")
public class Tracking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String awbTrackingId;

    @Column(name = "old_status")
    private String oldStatus;

    private String status;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Orders order;

    private LocalDateTime timestamp;


    public enum status {
        PROCESSING, SHIPPED, TRAVELLING_TO_NEARBY_LOCATION, DELIVERED, CANCELLED
    }
}
