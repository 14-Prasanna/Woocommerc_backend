package com.example.New_fetchto.service;

import com.example.New_fetchto.dto.EncryptedWebhookRequest;
import com.example.New_fetchto.dto.EncryptionResult;
import com.example.New_fetchto.dto.WebhookPayload;
import com.example.New_fetchto.model.Awb;
import com.example.New_fetchto.model.Seller;
import com.example.New_fetchto.repository.SellerRepository;
import com.example.New_fetchto.util.AESUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class AwbService {
    private final WebClient.Builder webClientBuilder;
    private final SellerRepository sellerRepository;
    private final ObjectMapper objectMapper;
    private static final Logger log = LoggerFactory.getLogger(AwbService.class);

    @Value("${webhook.make.url: http://localhost:10010/wp-json/fetchto/v1/update-awb}")
    private String defaultWebhookUrl;


    public void notifySeller(Awb awb, String status) {
        Seller seller = awb.getSeller();
        String webhookUrl = (seller.getWebhook_url() != null && !seller.getWebhook_url().isEmpty())
                ? seller.getWebhook_url()
                : defaultWebhookUrl;

        if (webhookUrl == null || webhookUrl.isEmpty()) {
            log.warn("No webhook URL configured for seller ID: {}", seller.getId());
            return;
        }

        try {
            // Prepare WebhookPayload with correct field names
            WebhookPayload payload = new WebhookPayload();
            payload.setSellerId(seller.getId());
            payload.setWooOrderId(awb.getWooOrderId());
            payload.setStatus(status);
            payload.setCourierName(awb.getCourierName());
            payload.setAWB(awb.getTrackingNumber());

            // Serialize payload to JSON
            String payloadJson = objectMapper.writeValueAsString(payload);

            // Retrieve seller's keys
            byte[] secretKeyBytes = Base64.getDecoder().decode(seller.getSecretKey());
            byte[] hmacKeyBytes = Base64.getDecoder().decode(seller.getHmac_key());
            SecretKey secretKey = new SecretKeySpec(secretKeyBytes, "AES");

            // Encrypt the payload
            EncryptionResult encryptionResult = AESUtil.encrypt(payloadJson, secretKey);
            byte[] iv = encryptionResult.getIv();
            byte[] tag = encryptionResult.getTag();
            byte[] ciphertext = encryptionResult.getCiphertext();

            // Combine ciphertext and tag
            byte[] combinedCiphertextAndTag = new byte[ciphertext.length + tag.length];
            System.arraycopy(ciphertext, 0, combinedCiphertextAndTag, 0, ciphertext.length);
            System.arraycopy(tag, 0, combinedCiphertextAndTag, ciphertext.length, tag.length);

            // Encode to Base64
            String ivBase64 = Base64.getEncoder().encodeToString(iv);
            String combinedCiphertextAndTagBase64 = Base64.getEncoder().encodeToString(combinedCiphertextAndTag);

            // Calculate HMAC
            String hmacSignature = AESUtil.calculateHmac(hmacKeyBytes, ivBase64, combinedCiphertextAndTagBase64);

            // Create encrypted webhook request
            EncryptedWebhookRequest encryptedRequest = new EncryptedWebhookRequest();
            encryptedRequest.setIv(ivBase64);
            encryptedRequest.setCiphertext(combinedCiphertextAndTagBase64);
            encryptedRequest.setHmacSignature(hmacSignature);

            // Send to webhook with retry mechanism
            webClientBuilder.build()
                    .post()
                    .uri(webhookUrl)
                    .bodyValue(encryptedRequest)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .retry(3) // Retry up to 3 times on failure
                    .doOnSuccess(v -> log.info("📤 Webhook sent successfully to: {}", webhookUrl))
                    .doOnError(e -> log.error("Failed to send webhook to {}: {}", webhookUrl, e.getMessage()))
                    .subscribe();

        } catch (Exception e) {
            log.error("Error encrypting or sending webhook for seller ID {}: {}", seller.getId(), e.getMessage());
        }
    }
}