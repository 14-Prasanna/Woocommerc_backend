package com.example.New_courier_office.service;

import com.example.New_courier_office.model.Tracking;
import com.example.New_courier_office.repository.OrderRepository;
import com.example.New_courier_office.repository.TrackingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackingService {

    private final TrackingRepository trackingRepository;
    private final OrderRepository orderRepository;

    public List<Tracking> findByAwbTrackingId(String awbTrackingId) {
        log.debug("Searching tracking records for AWB: {}", awbTrackingId);
        List<Tracking> trackingList = trackingRepository.findAllByAwbTrackingId(awbTrackingId);
        if (trackingList == null || trackingList.isEmpty()) {
            log.warn("No tracking records found for AWB: {}", awbTrackingId);
            return null;
        }
        log.info("Found {} tracking records for AWB: {}", trackingList.size(), awbTrackingId);
        return trackingList;
    }
}