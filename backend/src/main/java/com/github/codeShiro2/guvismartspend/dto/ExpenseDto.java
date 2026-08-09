package com.github.codeShiro2.guvismartspend.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ExpenseDto {
    private Long id;
    @NotNull private Long userId;
    @NotNull private Long categoryId;
    private String categoryName;
    @NotNull @DecimalMin(value = "0.01") private BigDecimal amount;
    private String description;
    @NotNull private LocalDate expenseDate;
}
