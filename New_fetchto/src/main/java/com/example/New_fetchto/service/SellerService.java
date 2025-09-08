package com.example.New_fetchto.service;

import com.example.New_fetchto.dto.SellerRegistrationRequest;
import com.example.New_fetchto.dto.SellerRegistrationResponse;
import com.example.New_fetchto.model.Seller;
import com.example.New_fetchto.repository.SellerRepository;
import com.example.New_fetchto.util.KeyGenerationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class SellerService {
    private final SellerRepository sellerRepository;

    public SellerRegistrationResponse registerSeller(SellerRegistrationRequest request) throws Exception {
        if (request.getCompany_name() == null || request.getEmail() == null) {
            throw new IllegalArgumentException("Company name and email are required");
        }
        if (sellerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }
        if (sellerRepository.findByCompanyName(request.getCompany_name()).isPresent()) {
            throw new IllegalArgumentException("Company name already exists");
        }

        SecretKey aesKey = KeyGenerationUtil.generateAESKey();
        SecretKey hmacKey = KeyGenerationUtil.generateHMACKey();

        Seller seller = new Seller();
        seller.setCompany_name(request.getCompany_name()); // Updated to companyName
        seller.setEmail(request.getEmail());
        seller.setCompany_register_url(request.getCompany_register_url());
        seller.setSecretKey(Base64.getEncoder().encodeToString(aesKey.getEncoded()));
        seller.setHmac_key(Base64.getEncoder().encodeToString(hmacKey.getEncoded()));

        Seller savedSeller;
        try {
            savedSeller = sellerRepository.save(seller);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Failed to save Seller due to duplicate data", e);
        }

        SellerRegistrationResponse response = new SellerRegistrationResponse();
        response.setSellerId(savedSeller.getId());
        response.setSecretKey(savedSeller.getSecretKey());
        response.setHmacKey(savedSeller.getHmac_key());
        return response;
    }
}