package com.example.New_fetchto.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatusUpdateMessage {
    private String wooOrderId;
    private String status;
    private String awbTrackingId;
}
