package com.venkataSai.seeds.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a seed / fertilizer product sold in the shop.
 * Supports both English and Telugu names as the shop serves
 * local farmers who are more comfortable with Telugu.
 *
 * Fields are inspired by the manual bill structure seen in the
 * paper bill: lot number, variety, company, rate, quantity.
 */
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Product name in English (e.g., "Paddy Seeds - BPT 5204")
     */
    @NotBlank(message = "English name is required")
    @Column(name = "english_name", nullable = false, length = 200)
    private String englishName;

    /**
     * Product name in Telugu (e.g., "వరి విత్తనాలు")
     * Stored in UTF-8 to support Devanagari / Telugu characters.
     */
    @Column(name = "telugu_name", length = 200)
    private String teluguName;

    /**
     * Lot number as shown on the manual bill (e.g., "0811")
     * Used for seed traceability and quality tracking.
     */
    @Column(name = "lot_no", length = 50)
    private String lotNo;

    /**
     * Crop variety (e.g., "BPT 5204", "NLR 34449")
     */
    @Column(name = "variety", length = 100)
    private String variety;

    /**
     * Seed company name (e.g., "Mahyco", "Rasi", "VNR Seeds", "Ankur")
     * The manual bill shows the shop distributes multiple companies.
     */
    @NotBlank(message = "Company name is required")
    @Column(name = "company_name", nullable = false, length = 100)
    private String companyName;

    /**
     * Selling price per unit (in Rupees).
     * Minimum Rs. 1.00 to avoid pricing errors.
     */
    @NotNull(message = "Selling price is required")
    @DecimalMin(value = "1.0", message = "Price must be at least Rs. 1")
    @Column(name = "selling_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal sellingPrice;

    /**
     * Available stock quantity (in bags / units).
     * Reduced automatically on every bill creation.
     */
    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock quantity cannot be negative")
    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity;

    /**
     * Soft-delete flag. Set to true instead of deleting the record
     * so old bills referencing this product remain intact.
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
