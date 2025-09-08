package com.example.New_courier_office.service;

import com.example.New_courier_office.config.*;
import com.example.New_courier_office.dto.StatusUpdateMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class StatusPublisher {

    private final RabbitTemplate rabbitTemplate;

    public StatusPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendStatusUpdate(String wooOrderId, String status, String awbTrackingId) {
        StatusUpdateMessage message = new StatusUpdateMessage(wooOrderId, status, awbTrackingId);
        log.debug("Preparing to send status update: {}", message);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                message
        );

        log.info("📤 Sent status update to RabbitMQ: wooOrderId={}, status={}, awbTrackingId={}",
                wooOrderId, status, awbTrackingId);
    }
}
