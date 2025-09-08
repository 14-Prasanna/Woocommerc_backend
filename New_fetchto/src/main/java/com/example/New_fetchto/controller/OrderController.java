package com.example.New_fetchto.controller;

import com.example.New_fetchto.dto.*;
import com.example.New_fetchto.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5175", "http://localhost:8082", "http://localhost:5175"}, // Add more origins if needed
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.OPTIONS}, // Handle OPTIONS for preflight
        allowedHeaders = {"Content-Type", "Authorization"},
        maxAge = 3600)
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/{sellerId}")
    public ResponseEntity<String> createOrder(@PathVariable Long sellerId, @RequestBody OrderRequest request) {
        try {
            System.out.println("📥 Incoming OrderRequest: " + request);
            String response = orderService.createOrder(sellerId, request);
            System.out.println("✅ Response: " + response);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException | SecurityException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/{sellerId}")
    public ResponseEntity<List<OrderResponse>> getOrders(@PathVariable Long sellerId) {
        List<OrderResponse> orders = orderService.getOrders(sellerId);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{sellerId}/{orderId}")
    public ResponseEntity<OrderDetailsResponse> getOrderDetails(@PathVariable Long sellerId, @PathVariable Long orderId) {
        OrderDetailsResponse details = orderService.getOrderDetails(sellerId, orderId);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/awb/{sellerId}/{orderId}")
    public ResponseEntity<String> updateCourier(@PathVariable Long sellerId, @PathVariable Long orderId, @RequestBody CourierNameUpdate courierNameUpdate) {
        System.out.println("Incoming Courier Update: " + courierNameUpdate);
        try {
            String response = orderService.updateCourier(sellerId, orderId, courierNameUpdate);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
}