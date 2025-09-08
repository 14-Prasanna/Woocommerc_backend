package com.example.New_fetchto.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SellerRegistrationResponse {
    private Long sellerId;

    @JsonProperty("secret_key")
    private String secretKey;

    @JsonProperty("hmac_key")
    private String hmacKey;
}