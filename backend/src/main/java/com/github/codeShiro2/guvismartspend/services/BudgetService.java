package com.github.codeShiro2.guvismartspend.services;

import com.github.codeShiro2.guvismartspend.dto.BudgetDto;
import com.github.codeShiro2.guvismartspend.entity.Budget;
import com.github.codeShiro2.guvismartspend.entity.User;
import com.github.codeShiro2.guvismartspend.exception.Exceptions.*;
import com.github.codeShiro2.guvismartspend.repository.BudgetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BudgetService {
    private final BudgetRepository budgetRepository;
    private final UserService userService;
    private final ExpenseService expenseService;
    private final NotificationService notificationService;

    public BudgetDto setBudget(BudgetDto dto) {
        User user = userService.getUserOrThrow(dto.getUserId());
        Budget budget = budgetRepository.findByUserIdAndMonth(dto.getUserId(), dto.getMonth())
                .orElse(Budget.builder().user(user).month(dto.getMonth()).build());
        budget.setAmount(dto.getAmount());
        return toDto(budgetRepository.save(budget));
    }

    public List<BudgetDto> getAll(Long userId) {
        return budgetRepository.findByUserId(userId).stream().map(this::toDto).toList();
    }

    public BudgetDto getForMonth(Long userId, String month) {
        return budgetRepository.findByUserIdAndMonth(userId, month)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("No budget set for " + month));
    }

    public Map<String, Object> checkAlert(Long userId, String month) {
        BigDecimal spent = expenseService.totalForMonth(userId, month);
        BigDecimal budgetAmount = budgetRepository.findByUserIdAndMonth(userId, month)
                .map(Budget::getAmount).orElse(BigDecimal.ZERO);
        Map<String, Object> result = new HashMap<>();
        result.put("month", month);
        result.put("totalSpent", spent);
        result.put("budgetAmount", budgetAmount);
        boolean exceeded = budgetAmount.compareTo(BigDecimal.ZERO) > 0 && spent.compareTo(budgetAmount) > 0;
        boolean nearLimit = !exceeded && budgetAmount.compareTo(BigDecimal.ZERO) > 0
                && spent.compareTo(budgetAmount.multiply(BigDecimal.valueOf(0.9))) >= 0;
        User user = userService.getUserOrThrow(userId);

        if (exceeded) {
            notificationService.sendToUser(
                    user,
                    "BUDGET_EXCEEDED",
                    "Budget Exceeded",
                    "Your budget for " + month + " has been exceeded!"
            );
        } else if (nearLimit) {
            notificationService.sendToUser(
                    user,
                    "BUDGET_NEAR_LIMIT",
                    "Budget Near Limit",
                    "You are close to your budget limit for " + month + "."
            );
        }
        result.put("exceeded", exceeded);
        result.put("nearLimit", nearLimit);
        result.put("message", exceeded ? "Budget exceeded for " + month + "!"
                : nearLimit ? "You are close to your budget limit for " + month
                : "Budget is under control");
        return result;
    }

    private BudgetDto toDto(Budget b) {
        return BudgetDto.builder().id(b.getId()).userId(b.getUser().getId())
                .month(b.getMonth()).amount(b.getAmount()).build();
    }
}
