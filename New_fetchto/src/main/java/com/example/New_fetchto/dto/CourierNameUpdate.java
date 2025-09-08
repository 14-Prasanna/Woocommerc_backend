package com.example.New_fetchto.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CourierNameUpdate {
    @JsonProperty("courierName")
    private String courierName;

    @JsonProperty("trackingNumber")
    private String trackingNumber;
}