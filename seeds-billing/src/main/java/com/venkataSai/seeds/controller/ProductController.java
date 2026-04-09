package com.venkataSai.seeds.controller;

import com.venkataSai.seeds.dto.ApiResponse;
import com.venkataSai.seeds.dto.ProductRequestDto;
import com.venkataSai.seeds.dto.ProductResponseDto;
import com.venkataSai.seeds.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for product management.
 *
 * Base URL: /api/products
 *
 * Endpoints:
 *   POST   /api/products              → Create product
 *   GET    /api/products              → List all active products
 *   GET    /api/products/{id}         → Get product by ID
 *   GET    /api/products/search?q=    → Search products
 *   PUT    /api/products/{id}         → Update product
 *   PATCH  /api/products/{id}/stock   → Update stock only
 *   DELETE /api/products/{id}         → Soft delete product
 */
@RestController
@RequestMapping("/products")
@CrossOrigin(origins = "*") // Allow access from local front-end / Postman
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Create a new product.
     * POST /api/products
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponseDto>> createProduct(
            @Valid @RequestBody ProductRequestDto request) {
        ProductResponseDto product = productService.createProduct(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(product, "Product added successfully"));
    }

    /**
     * Get all active products.
     * GET /api/products
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponseDto>>> getAllProducts() {
        List<ProductResponseDto> products = productService.getAllProducts();
        return ResponseEntity.ok(ApiResponse.success(products,
                products.size() + " products found"));
    }

    /**
     * Get a single product by ID.
     * GET /api/products/5
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponseDto>> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(productService.getProductById(id)));
    }

    /**
     * Search products by name, company, or variety.
     * GET /api/products/search?q=paddy
     * GET /api/products/search?q=వరి   (Telugu search)
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ProductResponseDto>>> searchProducts(
            @RequestParam(name = "q", defaultValue = "") String keyword) {
        List<ProductResponseDto> results = productService.searchProducts(keyword);
        return ResponseEntity.ok(ApiResponse.success(results,
                results.size() + " products found for '" + keyword + "'"));
    }

    /**
     * Update a product (all fields).
     * PUT /api/products/5
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponseDto>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDto request) {
        return ResponseEntity.ok(
                ApiResponse.success(productService.updateProduct(id, request), "Product updated successfully"));
    }

    /**
     * Update stock quantity only (when new stock arrives).
     * PATCH /api/products/5/stock?quantity=500
     */
    @PatchMapping("/{id}/stock")
    public ResponseEntity<ApiResponse<ProductResponseDto>> updateStock(
            @PathVariable Long id,
            @RequestParam int quantity) {
        return ResponseEntity.ok(
                ApiResponse.success(productService.updateStock(id, quantity), "Stock updated successfully"));
    }

    /**
     * Soft-delete a product (marks isActive = false).
     * DELETE /api/products/5
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Product deleted successfully"));
    }
}
