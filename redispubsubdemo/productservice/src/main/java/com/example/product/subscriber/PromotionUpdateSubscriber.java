package com.example.product.subscriber;

import com.example.product.dto.ProductPriceUpdateDTO;
import com.example.product.service.ProductCacheService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PromotionUpdateSubscriber implements MessageListener {

    private final ObjectMapper objectMapper;
    private final ProductCacheService productCacheService;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            // Convert message to JSON string
            String jsonMessage = new String(message.getBody());
            log.info("📨 Received promotion update message: {}", jsonMessage);

            // Parse JSON to DTO
            ProductPriceUpdateDTO updateDTO = objectMapper.readValue(
                    jsonMessage,
                    ProductPriceUpdateDTO.class
            );

            log.info("📋 Promotion update details:");
            log.info("   Product ID: {}", updateDTO.getProductId());
            log.info("   Old Price: ${}", updateDTO.getOldPrice());
            log.info("   New Price: ${}", updateDTO.getNewPrice());
            log.info("   Discount: {}%", updateDTO.getDiscountPercentage());
            log.info("   Type: {}", updateDTO.getPromotionType());

            // Xóa cache của sản phẩm để buộc lấy giá mới từ DB
            productCacheService.evictProductCache(updateDTO.getProductId());

            log.info("✅ Cache cleared for product: {}", updateDTO.getProductId());

        } catch (Exception e) {
            log.error("❌ Failed to process promotion update message: {}", e.getMessage(), e);
        }
    }
}