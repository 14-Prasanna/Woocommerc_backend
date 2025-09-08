package com.example.New_fetchto.service;

import com.example.New_fetchto.dto.StatusUpdateMessage;
import com.example.New_fetchto.model.Orders;
import com.example.New_fetchto.repository.AwbRepository;
import com.example.New_fetchto.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class StatusConsumer {

    private final AwbRepository awbRepository;
    private final OrderRepository orderRepository;
    private final AwbService awbService;

    public StatusConsumer(AwbRepository awbRepository, OrderRepository orderRepository, AwbService awbService) {
        this.awbRepository = awbRepository;
        this.orderRepository = orderRepository;
        this.awbService = awbService;
    }

    @RabbitListener(queues = "statusQueue")
    public void receiveStatus(StatusUpdateMessage message) {
        log.info("📥 Received Status Update: wooOrderId={}, status={}, awbTrackingId={}",
                message.getWooOrderId(), message.getStatus(), message.getAwbTrackingId());

        // 1. Find AWB by wooOrderId and trackingNumber
        awbRepository.findByWooOrderId(Long.valueOf(message.getWooOrderId()))
                .ifPresentOrElse(awb -> {
                    if (awb.getTrackingNumber().equals(message.getAwbTrackingId())) {


                        Orders order = awb.getOrder(); // relation from AWB → Orders
                        order.setStatus(Orders.OrderStatus.valueOf(message.getStatus()));
                        orderRepository.save(order);

                        // 3. Notify Seller via Webhook
                        awbService.notifySeller(awb, message.getStatus());
                        log.info("✅ Status updated and seller notified");

                    } else {
                        log.error("❌ Tracking number mismatch for WooOrderId {}", message.getWooOrderId());
                    }
                }, () -> log.error("❌ AWB not found for WooOrderId {}", message.getWooOrderId()));
    }
}
