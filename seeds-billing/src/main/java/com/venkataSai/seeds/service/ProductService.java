package com.venkataSai.seeds.service;

import com.venkataSai.seeds.dto.ProductRequestDto;
import com.venkataSai.seeds.dto.ProductResponseDto;
import com.venkataSai.seeds.exception.BusinessException;
import com.venkataSai.seeds.exception.ResourceNotFoundException;
import com.venkataSai.seeds.model.Product;
import com.venkataSai.seeds.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for product management.
 *
 * Design decisions for this seed shop:
 * - Soft delete: Products are never hard-deleted so old bill references remain valid.
 * - Duplicate check: Prevents the same product+company from being added twice.
 * - Stock is managed here (view/update) but reduced only from BillingService.
 */
@Service
@Transactional(readOnly = true)
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // ─── CREATE ───────────────────────────────────────────────────────────────

    @Transactional
    public ProductResponseDto createProduct(ProductRequestDto request) {
        // Prevent duplicates (same name + same company)
        if (productRepository.existsByEnglishNameIgnoreCaseAndCompanyNameIgnoreCaseAndIsActiveTrue(
                request.getEnglishName(), request.getCompanyName())) {
            throw BusinessException.duplicateProduct(request.getEnglishName(), request.getCompanyName());
        }

        Product product = Product.builder()
                .englishName(request.getEnglishName().trim())
                .teluguName(request.getTeluguName() != null ? request.getTeluguName().trim() : null)
                .lotNo(request.getLotNo())
                .variety(request.getVariety())
                .companyName(request.getCompanyName().trim())
                .sellingPrice(request.getSellingPrice())
                .stockQuantity(request.getStockQuantity())
                .isActive(true)
                .build();

        Product saved = productRepository.save(product);
        log.info("Product created: {} [ID: {}]", saved.getEnglishName(), saved.getId());
        return toResponseDto(saved);
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    public List<ProductResponseDto> getAllProducts() {
        return productRepository.findByIsActiveTrueOrderByEnglishNameAsc()
                .stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public ProductResponseDto getProductById(Long id) {
        Product product = findActiveProductById(id);
        return toResponseDto(product);
    }

    public List<ProductResponseDto> searchProducts(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAllProducts();
        }
        return productRepository.searchProducts(keyword.trim())
                .stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    @Transactional
    public ProductResponseDto updateProduct(Long id, ProductRequestDto request) {
        Product product = findActiveProductById(id);

        product.setEnglishName(request.getEnglishName().trim());
        product.setTeluguName(request.getTeluguName() != null ? request.getTeluguName().trim() : null);
        product.setLotNo(request.getLotNo());
        product.setVariety(request.getVariety());
        product.setCompanyName(request.getCompanyName().trim());
        product.setSellingPrice(request.getSellingPrice());
        product.setStockQuantity(request.getStockQuantity());

        Product updated = productRepository.save(product);
        log.info("Product updated: {} [ID: {}]", updated.getEnglishName(), updated.getId());
        return toResponseDto(updated);
    }

    /**
     * Update only the stock quantity (e.g., when new stock arrives).
     */
    @Transactional
    public ProductResponseDto updateStock(Long id, int newQuantity) {
        if (newQuantity < 0) {
            throw new BusinessException("Stock quantity cannot be negative");
        }
        Product product = findActiveProductById(id);
        product.setStockQuantity(newQuantity);
        return toResponseDto(productRepository.save(product));
    }

    // ─── DELETE (Soft) ────────────────────────────────────────────────────────

    @Transactional
    public void deleteProduct(Long id) {
        Product product = findActiveProductById(id);
        product.setIsActive(false);
        productRepository.save(product);
        log.info("Product soft-deleted: {} [ID: {}]", product.getEnglishName(), id);
    }

    // ─── INTERNAL HELPERS ─────────────────────────────────────────────────────

    /**
     * Used by BillingService to reduce stock when a bill is created.
     * Package-private so only the service layer can call it.
     */
    Product findActiveProductById(Long id) {
        return productRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> ResourceNotFoundException.product(id));
    }

    /**
     * Maps a Product entity to the response DTO.
     */
    ProductResponseDto toResponseDto(Product product) {
        return ProductResponseDto.builder()
                .id(product.getId())
                .englishName(product.getEnglishName())
                .teluguName(product.getTeluguName())
                .lotNo(product.getLotNo())
                .variety(product.getVariety())
                .companyName(product.getCompanyName())
                .sellingPrice(product.getSellingPrice())
                .stockQuantity(product.getStockQuantity())
                .isActive(product.getIsActive())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
