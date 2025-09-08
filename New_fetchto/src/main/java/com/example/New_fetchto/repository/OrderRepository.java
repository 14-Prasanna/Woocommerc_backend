package com.example.New_fetchto.repository;

import com.example.New_fetchto.model.Orders;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Orders, Long> {
    List<Orders> findBySeller_Id(Long sellerId);
}