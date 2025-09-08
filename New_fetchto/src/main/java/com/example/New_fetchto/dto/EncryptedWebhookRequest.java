package com.example.New_fetchto.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class EncryptedWebhookRequest {
    private String ciphertext;
    private String iv;
    @JsonProperty("hmacSignature")
    private String hmacSignature;
}