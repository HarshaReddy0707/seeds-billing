package com.venkataSai.seeds.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * A single line item in a bill.
 *
 * Represents one row in the manual bill's table:
 * | మొ. | పొ. | వివరము (Description) | లాట్ నెం. | ధర (Rate) | రూ. | పై. |
 *
 * Each BillItem links a product to a bill with quantity and computed total.
 */
@Entity
@Table(name = "bill_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Parent bill this item belongs to.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bill_id", nullable = false)
    private Bill bill;

    /**
     * The product being sold.
     * Stored as a reference — product details (name, company) are
     * fetched from the Product table, keeping data consistent.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /**
     * Number of units / bags sold.
     * Minimum 1 to prevent zero-quantity line items.
     */
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    /**
     * Selling price per unit at the time of billing.
     * Stored separately so historical bills aren't affected by future price changes.
     */
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /**
     * Line total = quantity × price.
     * Auto-calculated by the service layer before saving.
     */
    @Column(name = "total", nullable = false, precision = 12, scale = 2)
    private BigDecimal total;
}
