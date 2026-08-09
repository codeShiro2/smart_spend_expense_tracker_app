package com.github.codeShiro2.guvismartspend.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class BudgetDto {
    private Long id;
    @NotNull private Long userId;
    @NotBlank private String month; // yyyy-MM
    @NotNull @DecimalMin(value = "0.01") private BigDecimal amount;
}
