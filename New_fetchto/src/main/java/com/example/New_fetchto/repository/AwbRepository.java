package com.example.New_fetchto.repository;

import com.example.New_fetchto.model.Awb;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AwbRepository extends JpaRepository<Awb, Long> {
    Optional<Awb> findByWooOrderId(Long wooOrderId);

    @Query("SELECT s FROM Awb s WHERE s.trackingNumber =:trackingNumber ")
    Optional<Awb> findByTrackingNumber(String trackingNumber);
}