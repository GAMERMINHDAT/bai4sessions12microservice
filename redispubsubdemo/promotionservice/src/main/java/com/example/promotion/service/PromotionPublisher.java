package com.example.promotion.service;

import com.example.promotion.dto.PromotionEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class PromotionPublisher {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${redis.channel.promotion-updates}")
    private String channel;

    /**
     * Publish promotion update event to Redis channel
     */
    public void publishPromotionUpdate(PromotionEvent event) {
        try {
            // Set timestamp if not set
            if (event.getTimestamp() == null) {
                event.setTimestamp(LocalDateTime.now());
            }

            // Convert event to JSON
            String jsonMessage = objectMapper.writeValueAsString(event);

            // Publish to Redis channel
            redisTemplate.convertAndSend(channel, jsonMessage);

            log.info("📤 Published promotion update event:");
            log.info("   Channel: {}", channel);
            log.info("   Product: {} - {} (${} → ${})",
                    event.getProductId(),
                    event.getProductName(),
                    event.getOldPrice(),
                    event.getNewPrice());
            log.info("   Discount: {}%", event.getDiscountPercentage());
            log.info("   Timestamp: {}", event.getTimestamp());

        } catch (JsonProcessingException e) {
            log.error("❌ Failed to serialize promotion event: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to publish promotion update", e);
        } catch (Exception e) {
            log.error("❌ Failed to publish promotion event: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to publish promotion update", e);
        }
    }

    /**
     * Publish bulk promotion updates
     */
    public void publishBulkPromotionUpdate(java.util.List<PromotionEvent> events) {
        log.info("📤 Publishing {} promotion events", events.size());
        events.forEach(this::publishPromotionUpdate);
    }
}