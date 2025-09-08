package com.example.New_courier_office.repository;

import com.example.New_courier_office.model.Orders;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Orders, Long> {
}