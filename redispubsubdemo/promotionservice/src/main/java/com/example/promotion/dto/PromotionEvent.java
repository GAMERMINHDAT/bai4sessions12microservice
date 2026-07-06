package com.example.promotion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionEvent {
    private Long productId;
    private String productName;
    private Double oldPrice;
    private Double newPrice;
    private Double discountPercentage;
    private String promotionType; // FLASH_SALE, DISCOUNT, BUNDLE
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String updatedBy;
    private LocalDateTime timestamp;
}