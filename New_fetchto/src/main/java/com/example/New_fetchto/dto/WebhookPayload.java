package com.example.New_fetchto.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class WebhookPayload {
    @JsonProperty("sellerId")
    private Long sellerId;

    @JsonProperty("wooOrderId")
    private Long wooOrderId;

    @JsonProperty("status")
    private String status;

    @JsonProperty("courier_name")
    private String courierName;

    @JsonProperty("AWB")
    private String AWB;
}