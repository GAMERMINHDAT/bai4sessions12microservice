package com.example.promotion.controller;

import com.example.promotion.dto.PromotionEvent;
import com.example.promotion.service.PromotionPublisher;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/promotions")
@RequiredArgsConstructor
@Slf4j
public class PromotionController {

    private final PromotionPublisher promotionPublisher;

    /**
     * API cập nhật giá khuyến mãi cho 1 sản phẩm
     */
    @PostMapping("/update-price")
    public ResponseEntity<Map<String, Object>> updatePrice(@Valid @RequestBody PromotionEvent event) {
        log.info("📥 Received promotion update request: productId={}, newPrice={}",
                event.getProductId(), event.getNewPrice());

        // Set thông tin bổ sung
        if (event.getTimestamp() == null) {
            event.setTimestamp(LocalDateTime.now());
        }
        if (event.getUpdatedBy() == null) {
            event.setUpdatedBy("SYSTEM");
        }

        // Tính discount percentage nếu chưa có
        if (event.getDiscountPercentage() == null && event.getOldPrice() != null && event.getOldPrice() > 0) {
            double discount = ((event.getOldPrice() - event.getNewPrice()) / event.getOldPrice()) * 100;
            event.setDiscountPercentage(Math.round(discount * 10.0) / 10.0);
        }

        // Publish event
        promotionPublisher.publishPromotionUpdate(event);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Promotion update published successfully!");
        response.put("event", event);
        response.put("publishedAt", LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * API cập nhật giá khuyến mãi cho nhiều sản phẩm
     */
    @PostMapping("/update-prices/bulk")
    public ResponseEntity<Map<String, Object>> updatePrices(@RequestBody java.util.List<PromotionEvent> events) {
        log.info("📥 Received bulk promotion update: {} products", events.size());

        // Set thông tin bổ sung cho từng event
        events.forEach(event -> {
            if (event.getTimestamp() == null) {
                event.setTimestamp(LocalDateTime.now());
            }
            if (event.getUpdatedBy() == null) {
                event.setUpdatedBy("SYSTEM");
            }
            if (event.getDiscountPercentage() == null && event.getOldPrice() != null && event.getOldPrice() > 0) {
                double discount = ((event.getOldPrice() - event.getNewPrice()) / event.getOldPrice()) * 100;
                event.setDiscountPercentage(Math.round(discount * 10.0) / 10.0);
            }
        });

        promotionPublisher.publishBulkPromotionUpdate(events);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Bulk promotion updates published successfully!");
        response.put("totalEvents", events.size());
        response.put("publishedAt", LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * API test ping (kiểm tra service đã hoạt động)
     */
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("Promotion Service is running!");
    }
}