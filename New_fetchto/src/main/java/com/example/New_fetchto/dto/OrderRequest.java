package com.example.New_fetchto.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class OrderRequest {
    private String ciphertext;
    private String iv;
    @JsonProperty("hmac_signature") // or "hmac_signature"
    private String hmacSignature;
}