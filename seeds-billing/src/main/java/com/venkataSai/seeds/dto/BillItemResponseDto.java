package com.venkataSai.seeds.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillItemResponseDto {

    private Long id;
    private Long productId;
    private String productEnglishName;
    private String productTeluguName;
    private String companyName;
    private String lotNo;
    private String variety;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal total;
}
