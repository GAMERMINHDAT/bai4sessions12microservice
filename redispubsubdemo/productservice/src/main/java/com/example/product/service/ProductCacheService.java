package com.example.product.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductCacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_PREFIX = "product:";

    /**
     * Get product from cache
     */
    public Object getProductFromCache(Long productId) {
        String key = CACHE_PREFIX + productId;
        Object cached = redisTemplate.opsForValue().get(key);

        if (cached != null) {
            log.info("✅ Cache HIT for product: {}", productId);
        } else {
            log.info("❌ Cache MISS for product: {}", productId);
        }

        return cached;
    }

    /**
     * Save product to cache
     */
    public void saveProductToCache(Long productId, Object product, long ttlSeconds) {
        String key = CACHE_PREFIX + productId;
        redisTemplate.opsForValue().set(key, product, ttlSeconds, TimeUnit.SECONDS);
        log.info("📦 Product cached: {} (TTL: {}s)", productId, ttlSeconds);
    }

    /**
     * Evict product from cache (Xóa cache)
     */
    public void evictProductCache(Long productId) {
        String key = CACHE_PREFIX + productId;
        Boolean deleted = redisTemplate.delete(key);

        if (Boolean.TRUE.equals(deleted)) {
            log.info("🗑️ Cache evicted for product: {}", productId);
        } else {
            log.info("ℹ️ No cache to evict for product: {}", productId);
        }
    }

    /**
     * Evict all product caches
     */
    public void evictAllProductCaches() {
        // Cách 1: Xóa các key có prefix (không an toàn)
        // redisTemplate.delete(redisTemplate.keys(CACHE_PREFIX + "*"));

        // Cách 2: Không nên xóa tất cả trong production
        log.warn("⚠️ Bulk cache eviction not recommended!");
    }
}