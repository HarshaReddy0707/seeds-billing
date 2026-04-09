package com.venkataSai.seeds.dto;

import com.venkataSai.seeds.enums.CustomerType;
import com.venkataSai.seeds.enums.PaymentType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Full bill response — mirrors the printed paper bill layout.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillResponseDto {

    private Long id;
    private String invoiceNumber;       // e.g., VSS-2024-000001
    private String customerName;
    private String village;
    private String mobileNumber;
    private CustomerType customerType;
    private String gstNumber;
    private PaymentType paymentType;
    private LocalDate billDate;
    private BigDecimal subTotal;
    private BigDecimal gstAmount;
    private BigDecimal totalAmount;
    private List<BillItemResponseDto> items;
    private LocalDateTime createdAt;
}
