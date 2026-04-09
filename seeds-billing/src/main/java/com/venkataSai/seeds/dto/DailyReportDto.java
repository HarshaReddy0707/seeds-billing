package com.venkataSai.seeds.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Daily sales report — answers the key business questions:
 * "How many bills did we generate today?"
 * "How much did we collect in cash?"
 * "How much GST do we owe?"
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyReportDto {

    private LocalDate reportDate;

    /** Total number of bills generated on this date */
    private long totalBills;

    /** Total sales revenue (subTotal + GST) */
    private BigDecimal totalSales;

    /** Total GST collected (only from DEALER customers) */
    private BigDecimal totalGst;

    /** Sales from FARMER customers (no GST) */
    private BigDecimal farmerSales;

    /** Sales from DEALER customers (includes GST) */
    private BigDecimal dealerSales;

    /** Net sales excluding GST */
    private BigDecimal netSalesExcludingGst;
}
