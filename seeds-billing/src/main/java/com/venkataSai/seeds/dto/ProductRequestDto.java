package com.venkataSai.seeds.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Used for both CREATE and UPDATE product requests.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequestDto {

    @NotBlank(message = "English name is required")
    private String englishName;

    /** Telugu name — optional but recommended for the shop owner */
    private String teluguName;

    /** Lot number printed on the seed packet */
    private String lotNo;

    /** Seed variety (e.g., BPT 5204, NLR 34449) */
    private String variety;

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotNull(message = "Selling price is required")
    @DecimalMin(value = "1.0", message = "Price must be at least Rs. 1")
    private BigDecimal sellingPrice;

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock quantity cannot be negative")
    private Integer stockQuantity;
}
