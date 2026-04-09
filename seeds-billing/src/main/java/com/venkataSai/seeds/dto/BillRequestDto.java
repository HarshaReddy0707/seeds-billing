package com.venkataSai.seeds.dto;

import com.venkataSai.seeds.enums.CustomerType;
import com.venkataSai.seeds.enums.PaymentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

/**
 * Full bill creation request.
 * Matches the fields on the physical paper bill from Venkata Sai Seeds.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillRequestDto {

    /** Customer name — Telugu or English (e.g., "శ్రీ రంగారావు") */
    @NotBlank(message = "Customer name is required")
    private String customerName;

    /** Village / mandal of the customer */
    private String village;

    /** 10-digit Indian mobile number */
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit mobile number")
    private String mobileNumber;

    /** FARMER (no GST) or DEALER (GST applied) */
    @NotNull(message = "Customer type is required")
    private CustomerType customerType;

    /**
     * GST number — mandatory when customerType is DEALER.
     * Validated in the service layer.
     */
    private String gstNumber;

    /** CASH or CREDIT */
    @NotNull(message = "Payment type is required")
    private PaymentType paymentType;

    /** At least one item must be in the bill */
    @NotEmpty(message = "Bill must have at least one item")
    @Valid
    private List<BillItemRequestDto> items;
}
