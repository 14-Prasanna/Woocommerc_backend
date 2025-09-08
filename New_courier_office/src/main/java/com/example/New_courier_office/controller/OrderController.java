package com.example.New_courier_office.controller;

import com.example.New_courier_office.dto.OrderFrontendResponse;
import com.example.New_courier_office.dto.OrderRequest;
import com.example.New_courier_office.dto.OrderResponse;
import com.example.New_courier_office.dto.StatusUpdateRequest;
import com.example.New_courier_office.model.Tracking;
import com.example.New_courier_office.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:8081", "http://localhost:5173"})
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/orders/create")
    public ResponseEntity<OrderResponse> createOrder(@RequestBody OrderRequest request) {
        log.debug("Received create order request: {}", request);
        OrderResponse response = orderService.createOrder(request);
        log.info("Created order with tracking number: {}", response.getTrackingNumber());
        return ResponseEntity.status(201).body(response);
    }

    @GetMapping("/orders")
    public ResponseEntity<List<OrderFrontendResponse>> getAllOrders() {
        log.debug("Fetching all orders");
        List<OrderFrontendResponse> orders = orderService.getAllOrders();
        log.info("Retrieved {} orders", orders.size());
        return ResponseEntity.ok(orders);
    }


    @PostMapping("/tracking/{awbTrackingId}/status")
    public ResponseEntity<Tracking> updateTrackingStatus(@PathVariable String awbTrackingId,
                                                         @RequestBody StatusUpdateRequest statusUpdateRequest) {
        log.debug("Received status update request for AWB: {}, new status: {}",
                awbTrackingId, statusUpdateRequest.getStatus());
        Tracking updatedTracking = orderService.updateTrackingStatus(awbTrackingId, statusUpdateRequest.getStatus());
        log.info("Updated status for AWB: {} to {}", awbTrackingId, updatedTracking.getStatus());
        return ResponseEntity.ok(updatedTracking);
    }
}