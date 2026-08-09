package com.github.codeShiro2.guvismartspend.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class DashboardStatsDto {
    private String month;
    private BigDecimal totalSpent;
    private BigDecimal budgetAmount;
    private BigDecimal remainingBudget;
    private double budgetUsedPercent;
    private boolean budgetExceeded;
    private long expenseCount;
    private Map<String, BigDecimal> categoryWiseTotal;
    private List<ExpenseDto> recentExpenses;
}
