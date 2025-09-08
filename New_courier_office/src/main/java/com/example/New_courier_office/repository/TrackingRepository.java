package com.example.New_courier_office.repository;

import com.example.New_courier_office.model.Tracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrackingRepository extends JpaRepository<Tracking, Long> {

    // Find by AWB Tracking Id (single record, likely the latest)
    Tracking findByAwbTrackingId(String awbTrackingId);

    // Find all by AWB Tracking Id (multiple records for history)
    @Query("SELECT t FROM Tracking t WHERE t.awbTrackingId = :awbTrackingId ORDER BY t.timestamp DESC")
    List<Tracking> findAllByAwbTrackingId(@Param("awbTrackingId") String awbTrackingId);

    // Find by Order Id (via order relation)
    Tracking findByOrderId(Long orderId);
}