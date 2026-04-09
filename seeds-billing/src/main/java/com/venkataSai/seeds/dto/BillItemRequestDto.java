package com.venkataSai.seeds.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * One line item in a bill creation request.
 * Price is optional — if not provided, the product's current selling price is used.
 * This allows quick billing without re-entering prices for every item.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillItemRequestDto {

    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    /**
     * Override price (optional).
     * If provided, this price is used instead of the product's default price.
     * Useful for dealer discounts or promotional prices.
     */
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal priceOverride;
}
