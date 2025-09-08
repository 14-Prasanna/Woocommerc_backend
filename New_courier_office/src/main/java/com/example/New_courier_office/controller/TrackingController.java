package com.example.New_courier_office.controller;

import com.example.New_courier_office.model.Tracking;
import com.example.New_courier_office.service.TrackingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5174", "http://localhost:5173"})
@Slf4j
public class TrackingController {

    private final TrackingService trackingService;

    @GetMapping("/tracking/{awbTrackingId}")
    public ResponseEntity<List<Tracking>> findByAwbTrackingId(@PathVariable String awbTrackingId) {
        System.out.print(awbTrackingId);
        log.debug("Fetching tracking data for AWB: {}", awbTrackingId);
        List<Tracking> trackingList = trackingService.findByAwbTrackingId(awbTrackingId);
        if (trackingList == null || trackingList.isEmpty()) {
            log.warn("No tracking data found for AWB: {}", awbTrackingId);
            return ResponseEntity.notFound().build();
        }
        log.info("Retrieved {} tracking records for AWB: {}", trackingList.size(), awbTrackingId);
        return ResponseEntity.ok(trackingList);
    }
}