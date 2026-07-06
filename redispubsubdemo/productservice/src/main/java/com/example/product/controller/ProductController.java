package com.example.product.controller;

import com.example.product.dto.ProductDTO;
import com.example.product.entity.Product;
import com.example.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    /**
     * Get product by ID (with cache)
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProduct(@PathVariable Long id) {
        log.info("📥 Get product request: {}", id);
        ProductDTO product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    /**
     * Get all products
     */
    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        log.info("📥 Get all products request");
        List<ProductDTO> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * Create product
     */
    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody Product product) {
        log.info("📥 Create product request: {}", product.getName());
        ProductDTO created = productService.createProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Update product price
     */
    @PutMapping("/{id}/price")
    public ResponseEntity<ProductDTO> updatePrice(
            @PathVariable Long id,
            @RequestParam Double newPrice) {
        log.info("📥 Update price request: {} → ${}", id, newPrice);
        ProductDTO updated = productService.updateProductPrice(id, newPrice);
        return ResponseEntity.ok(updated);
    }

    /**
     * Update promotion price
     */
    @PutMapping("/{id}/promotion")
    public ResponseEntity<ProductDTO> updatePromotion(
            @PathVariable Long id,
            @RequestParam Double promotionPrice) {
        log.info("📥 Update promotion request: {} → ${}", id, promotionPrice);
        ProductDTO updated = productService.updatePromotionPrice(id, promotionPrice);
        return ResponseEntity.ok(updated);
    }

    /**
     * API test ping
     */
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("Product Service is running!");
    }
}