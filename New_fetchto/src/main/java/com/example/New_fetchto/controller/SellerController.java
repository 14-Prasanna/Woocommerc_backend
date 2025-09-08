package com.example.New_fetchto.controller;

import com.example.New_fetchto.dto.SellerRegistrationRequest;
import com.example.New_fetchto.dto.SellerRegistrationResponse;
import com.example.New_fetchto.dto.WebhookRequest;
import com.example.New_fetchto.model.Seller;
import com.example.New_fetchto.repository.SellerRepository;
import com.example.New_fetchto.service.SellerService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5175", "http://localhost:8082", "http://localhost:5174"}, // Add more origins if needed
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.OPTIONS}, // Handle OPTIONS for preflight
        allowedHeaders = {"Content-Type", "Authorization"},
        maxAge = 3600)

@RequestMapping("/api/sellers")
@RequiredArgsConstructor
public class SellerController {
    private final SellerService sellerService;
    private final SellerRepository sellerRepository;

    @PostMapping("/register")
    public ResponseEntity<SellerRegistrationResponse> register(@Valid @RequestBody SellerRegistrationRequest request) {
        log.info("Received request: {}", request);
        try {
            SellerRegistrationResponse response = sellerService.registerSeller(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Validation error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            log.error("Unexpected error: {}", e.getMessage());
            return ResponseEntity.status(500).body(null);
        }
    }

    @PutMapping("/{id}/webhook")
    public ResponseEntity<String> updateWebhook(@PathVariable Long id, @RequestBody WebhookRequest webhookRequest) {
        Seller seller = sellerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Seller not found"));
        seller.setWebhook_url(webhookRequest.getWebhookUrl());
        sellerRepository.save(seller);
        return ResponseEntity.ok("Webhook updated successfully");
    }

}