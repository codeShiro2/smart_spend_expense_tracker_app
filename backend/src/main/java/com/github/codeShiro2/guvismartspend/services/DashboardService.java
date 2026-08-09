package com.github.codeShiro2.guvismartspend.services;

import com.github.codeShiro2.guvismartspend.dto.ExpenseDto;
import com.github.codeShiro2.guvismartspend.dto.DashboardStatsDto;
import com.github.codeShiro2.guvismartspend.entity.Budget;
import com.github.codeShiro2.guvismartspend.entity.Expense;
import com.github.codeShiro2.guvismartspend.repository.BudgetRepository;
import com.github.codeShiro2.guvismartspend.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final ExpenseService expenseService;
    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;

    public DashboardStatsDto getStats(Long userId, String month) {
        String targetMonth = (month == null || month.isBlank()) ? YearMonth.now().toString() : month;
        List<Expense> expenses = expenseService.getForMonth(userId, targetMonth);

        BigDecimal total = expenses.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> categoryWise = expenses.stream().collect(Collectors.groupingBy(
                e -> e.getCategory().getName(), LinkedHashMap::new,
                Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)));

        BigDecimal budgetAmount = budgetRepository.findByUserIdAndMonth(userId, targetMonth)
                .map(Budget::getAmount).orElse(BigDecimal.ZERO);

        BigDecimal remaining = budgetAmount.subtract(total);
        double usedPercent = budgetAmount.compareTo(BigDecimal.ZERO) > 0
                ? total.divide(budgetAmount, 4, RoundingMode.HALF_UP).doubleValue() * 100 : 0;

        List<ExpenseDto> recent = expenseRepository.findTop5ByUserIdOrderByExpenseDateDesc(userId)
                .stream().map(expenseService::toDto).toList();

        return DashboardStatsDto.builder()
                .month(targetMonth).totalSpent(total).budgetAmount(budgetAmount)
                .remainingBudget(remaining).budgetUsedPercent(Math.round(usedPercent * 100.0) / 100.0)
                .budgetExceeded(remaining.compareTo(BigDecimal.ZERO) < 0)
                .expenseCount(expenses.size()).categoryWiseTotal(categoryWise).recentExpenses(recent)
                .build();
    }
}
