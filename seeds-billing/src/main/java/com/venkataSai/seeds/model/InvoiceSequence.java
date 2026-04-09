package com.venkataSai.seeds.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Maintains a per-year invoice counter so that invoice numbers are:
 *   VSS-2024-000001
 *   VSS-2024-000002
 *   ...
 *   VSS-2025-000001   (resets each year)
 *
 * This approach is safer than relying on database sequences alone
 * because it supports year-wise numbering and easy auditing.
 */
@Entity
@Table(name = "invoice_sequence")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceSequence {

    @Id
    @Column(name = "year")
    private Integer year;

    /**
     * Last used invoice number for this year.
     * Incremented atomically inside a transaction.
     */
    @Column(name = "last_sequence", nullable = false)
    @Builder.Default
    private Long lastSequence = 0L;
}
