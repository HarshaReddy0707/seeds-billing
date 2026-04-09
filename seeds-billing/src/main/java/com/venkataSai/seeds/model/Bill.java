package com.venkataSai.seeds.model;

import com.venkataSai.seeds.enums.CustomerType;
import com.venkataSai.seeds.enums.PaymentType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a complete sales bill.
 *
 * Mirrors the paper bill structure from Venkata Sai Seeds & General Stores:
 * - Book No / Bill No   → invoiceNumber (auto-generated)
 * - Customer name, village → customerName, village
 * - Cash / Credit        → paymentType
 * - Total amount         → totalAmount
 * - GST                  → gstAmount (dealers only)
 *
 * The shop generates 600–700 bills daily during peak season.
 * Invoice number is unique and auto-incremented per year.
 */
@Entity
@Table(name = "bills", indexes = {
        @Index(name = "idx_invoice_number", columnList = "invoice_number", unique = true),
        @Index(name = "idx_bill_date", columnList = "bill_date"),
        @Index(name = "idx_mobile_number", columnList = "mobile_number")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Auto-generated unique invoice number.
     * Format: VSS-2024-000001
     * (VSS = Venkata Sai Seeds)
     */
    @Column(name = "invoice_number", nullable = false, unique = true, length = 30)
    private String invoiceNumber;

    /**
     * Customer / farmer name in Telugu or English.
     * On the manual bill this is "శ్రీ..." (Sri...)
     */
    @NotBlank(message = "Customer name is required")
    @Column(name = "customer_name", nullable = false, length = 200)
    private String customerName;

    /**
     * Village / area of the customer.
     * Helps the shop owner identify local vs. distant customers.
     */
    @Column(name = "village", length = 100)
    private String village;

    /**
     * Mobile number for follow-up and credit tracking.
     * 10-digit Indian mobile number.
     */
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit mobile number")
    @Column(name = "mobile_number", length = 10)
    private String mobileNumber;

    /**
     * FARMER = retail customer, no GST.
     * DEALER = wholesale customer, GST applied.
     */
    @NotNull(message = "Customer type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "customer_type", nullable = false, length = 20)
    private CustomerType customerType;

    /**
     * GST number of the dealer (required only when customerType = DEALER).
     */
    @Column(name = "gst_number", length = 15)
    private String gstNumber;

    /**
     * CASH or CREDIT — matches "Cash / Credit" on the manual bill.
     */
    @NotNull(message = "Payment type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", nullable = false, length = 10)
    private PaymentType paymentType;

    /**
     * Date of the bill. Auto-set to today when the bill is created.
     */
    @Column(name = "bill_date", nullable = false)
    private LocalDate billDate;

    /**
     * Sum of all line item totals (before GST).
     */
    @Column(name = "sub_total", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal subTotal = BigDecimal.ZERO;

    /**
     * GST amount (18% of subTotal, only for DEALER customers).
     * Zero for FARMER customers.
     */
    @Column(name = "gst_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal gstAmount = BigDecimal.ZERO;

    /**
     * Final payable amount = subTotal + gstAmount.
     */
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /**
     * List of products included in this bill.
     * A single bill can have multiple products (line items).
     */
    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<BillItem> billItems = new ArrayList<>();

    /**
     * Timestamp when the bill record was created in the system.
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ---- Helper method ----
    public void addBillItem(BillItem item) {
        item.setBill(this);
        this.billItems.add(item);
    }
}
