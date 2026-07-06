package com.example.product.service;

import com.example.product.dto.ProductDTO;
import com.example.product.entity.Product;
import com.example.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductCacheService cacheService;

    private static final long CACHE_TTL_SECONDS = 300; // 5 minutes

    /**
     * Get product by ID (with cache)
     */
    public ProductDTO getProductById(Long id) {
        // 1. Try to get from cache
        Object cachedProduct = cacheService.getProductFromCache(id);

        if (cachedProduct != null) {
            // Cache hit - convert and return
            if (cachedProduct instanceof Product) {
                return convertToDTO((Product) cachedProduct);
            }
        }

        // 2. Cache miss - get from database
        log.info("📖 Fetching product from database: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));

        // 3. Save to cache
        cacheService.saveProductToCache(id, product, CACHE_TTL_SECONDS);

        return convertToDTO(product);
    }

    /**
     * Get product from database (bypass cache)
     */
    public Product getProductFromDB(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    /**
     * Update product price
     */
    public ProductDTO updateProductPrice(Long id, Double newPrice) {
        Product product = getProductFromDB(id);
        Double oldPrice = product.getPrice();

        product.setPrice(newPrice);
        Product updated = productRepository.save(product);

        log.info("💰 Product price updated: {} (${} → ${})", id, oldPrice, newPrice);

        // Clear cache after update
        cacheService.evictProductCache(id);

        return convertToDTO(updated);
    }

    /**
     * Update promotion price
     */
    public ProductDTO updatePromotionPrice(Long id, Double promotionPrice) {
        Product product = getProductFromDB(id);

        product.setPromotionPrice(promotionPrice);
        product.setIsOnPromotion(promotionPrice != null && promotionPrice < product.getPrice());

        Product updated = productRepository.save(product);

        log.info("🏷️ Promotion price updated: {} (${})", id, promotionPrice);

        // Clear cache after update
        cacheService.evictProductCache(id);

        return convertToDTO(updated);
    }

    /**
     * Get all products
     */
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Create product
     */
    public ProductDTO createProduct(Product product) {
        Product saved = productRepository.save(product);
        log.info("📦 Product created: {}", saved.getId());
        return convertToDTO(saved);
    }

    /**
     * Convert entity to DTO
     */
    private ProductDTO convertToDTO(Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .promotionPrice(product.getPromotionPrice())
                .isOnPromotion(product.getIsOnPromotion())
                .stock(product.getStock())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}