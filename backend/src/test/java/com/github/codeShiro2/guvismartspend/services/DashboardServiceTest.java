package com.github.codeShiro2.guvismartspend.services;

import com.github.codeShiro2.guvismartspend.dto.DashboardStatsDto;
import com.github.codeShiro2.guvismartspend.dto.ExpenseDto;
import com.github.codeShiro2.guvismartspend.entity.Budget;
import com.github.codeShiro2.guvismartspend.entity.Category;
import com.github.codeShiro2.guvismartspend.entity.Expense;
import com.github.codeShiro2.guvismartspend.entity.User;
import com.github.codeShiro2.guvismartspend.repository.BudgetRepository;
import com.github.codeShiro2.guvismartspend.repository.ExpenseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {
    @Mock
    private ExpenseService expenseService;

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private BudgetRepository budgetRepository;

    @InjectMocks
    private DashboardService dashboardService;

    private User user;
    private Category foodCategory;
    private Category transportCategory;
    private Expense foodExpense;
    private Expense transportExpense;
    private Budget budget;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .build();

        foodCategory = Category.builder()
                .id(1L)
                .name("Food")
                .user(user)
                .build();

        transportCategory = Category.builder()
                .id(2L)
                .name("Transport")
                .user(user)
                .build();

        foodExpense = Expense.builder()
                .id(1L)
                .user(user)
                .category(foodCategory)
                .amount(new BigDecimal("200.00"))
                .description("Lunch")
                .expenseDate(LocalDate.of(2026, 8, 5))
                .build();

        transportExpense = Expense.builder()
                .id(2L)
                .user(user)
                .category(transportCategory)
                .amount(new BigDecimal("100.00"))
                .description("Bus")
                .expenseDate(LocalDate.of(2026, 8, 6))
                .build();

        budget = Budget.builder()
                .id(1L)
                .user(user)
                .month("2026-08")
                .amount(new BigDecimal("1000.00"))
                .build();
    }

    @Test
    void getStats_shouldCalculateDashboardStats() {
        String month = "2026-08";

        ExpenseDto foodDto = ExpenseDto.builder()
                .id(1L)
                .userId(1L)
                .categoryId(1L)
                .categoryName("Food")
                .amount(new BigDecimal("200.00"))
                .description("Lunch")
                .expenseDate(LocalDate.of(2026, 8, 5))
                .build();

        when(expenseService.getForMonth(1L, month))
                .thenReturn(List.of(foodExpense, transportExpense));

        when(budgetRepository.findByUserIdAndMonth(1L, month))
                .thenReturn(Optional.of(budget));

        when(expenseRepository.findTop5ByUserIdOrderByExpenseDateDesc(1L))
                .thenReturn(List.of(foodExpense));

        when(expenseService.toDto(foodExpense))
                .thenReturn(foodDto);

        DashboardStatsDto result = dashboardService.getStats(1L, month);

        assertNotNull(result);

        assertEquals("2026-08", result.getMonth());
        assertEquals(new BigDecimal("300.00"), result.getTotalSpent());
        assertEquals(new BigDecimal("1000.00"), result.getBudgetAmount());
        assertEquals(new BigDecimal("700.00"), result.getRemainingBudget());

        assertEquals(30.0, result.getBudgetUsedPercent());
        assertFalse(result.isBudgetExceeded());
        assertEquals(2, result.getExpenseCount());

        assertEquals(new BigDecimal("200.00"),
                result.getCategoryWiseTotal().get("Food"));

        assertEquals(new BigDecimal("100.00"),
                result.getCategoryWiseTotal().get("Transport"));

        assertEquals(1, result.getRecentExpenses().size());
        assertEquals(foodDto, result.getRecentExpenses().get(0));

        verify(expenseService).getForMonth(1L, month);
        verify(budgetRepository).findByUserIdAndMonth(1L, month);
        verify(expenseRepository).findTop5ByUserIdOrderByExpenseDateDesc(1L);
        verify(expenseService).toDto(foodExpense);
    }

    @Test
    void getStats_shouldUseCurrentMonthWhenMonthIsNull() {
        String currentMonth = YearMonth.now().toString();

        when(expenseService.getForMonth(1L, currentMonth))
                .thenReturn(List.of());

        when(budgetRepository.findByUserIdAndMonth(1L, currentMonth))
                .thenReturn(Optional.empty());

        when(expenseRepository.findTop5ByUserIdOrderByExpenseDateDesc(1L))
                .thenReturn(List.of());

        DashboardStatsDto result = dashboardService.getStats(1L, null);

        assertNotNull(result);
        assertEquals(currentMonth, result.getMonth());
        assertEquals(BigDecimal.ZERO, result.getTotalSpent());
        assertEquals(BigDecimal.ZERO, result.getBudgetAmount());
        assertEquals(BigDecimal.ZERO, result.getRemainingBudget());
        assertEquals(0.0, result.getBudgetUsedPercent());
        assertFalse(result.isBudgetExceeded());

        verify(expenseService).getForMonth(1L, currentMonth);
    }

    @Test
    void getStats_shouldUseCurrentMonthWhenMonthIsBlank() {
        String currentMonth = YearMonth.now().toString();

        when(expenseService.getForMonth(1L, currentMonth))
                .thenReturn(List.of());

        when(budgetRepository.findByUserIdAndMonth(1L, currentMonth))
                .thenReturn(Optional.empty());

        when(expenseRepository.findTop5ByUserIdOrderByExpenseDateDesc(1L))
                .thenReturn(List.of());

        DashboardStatsDto result = dashboardService.getStats(1L, "   ");

        assertNotNull(result);
        assertEquals(currentMonth, result.getMonth());

        verify(expenseService).getForMonth(1L, currentMonth);
    }

    @Test
    void getStats_shouldReturnZeroPercentWhenBudgetIsZero() {
        String month = "2026-08";

        when(expenseService.getForMonth(1L, month))
                .thenReturn(List.of(foodExpense));

        when(budgetRepository.findByUserIdAndMonth(1L, month))
                .thenReturn(Optional.empty());

        when(expenseRepository.findTop5ByUserIdOrderByExpenseDateDesc(1L))
                .thenReturn(List.of());

        DashboardStatsDto result = dashboardService.getStats(1L, month);

        assertEquals(new BigDecimal("200.00"), result.getTotalSpent());
        assertEquals(BigDecimal.ZERO, result.getBudgetAmount());
        assertEquals(new BigDecimal("-200.00"), result.getRemainingBudget());
        assertEquals(0.0, result.getBudgetUsedPercent());
        assertTrue(result.isBudgetExceeded());
    }

    @Test
    void getStats_shouldDetectBudgetExceeded() {
        String month = "2026-08";

        Budget smallBudget = Budget.builder()
                .id(1L)
                .user(user)
                .month(month)
                .amount(new BigDecimal("100.00"))
                .build();

        when(expenseService.getForMonth(1L, month))
                .thenReturn(List.of(foodExpense, transportExpense));

        when(budgetRepository.findByUserIdAndMonth(1L, month))
                .thenReturn(Optional.of(smallBudget));

        when(expenseRepository.findTop5ByUserIdOrderByExpenseDateDesc(1L))
                .thenReturn(List.of());

        DashboardStatsDto result = dashboardService.getStats(1L, month);

        assertEquals(new BigDecimal("300.00"), result.getTotalSpent());
        assertEquals(new BigDecimal("100.00"), result.getBudgetAmount());
        assertEquals(new BigDecimal("-200.00"), result.getRemainingBudget());

        assertEquals(300.0, result.getBudgetUsedPercent());
        assertTrue(result.isBudgetExceeded());
    }

    @Test
    void getStats_shouldAggregateExpensesByCategory() {
        String month = "2026-08";

        Expense secondFoodExpense = Expense.builder()
                .id(3L)
                .user(user)
                .category(foodCategory)
                .amount(new BigDecimal("150.00"))
                .description("Dinner")
                .expenseDate(LocalDate.of(2026, 8, 7))
                .build();

        when(expenseService.getForMonth(1L, month))
                .thenReturn(List.of(foodExpense, secondFoodExpense, transportExpense));

        when(budgetRepository.findByUserIdAndMonth(1L, month))
                .thenReturn(Optional.empty());

        when(expenseRepository.findTop5ByUserIdOrderByExpenseDateDesc(1L))
                .thenReturn(List.of());

        DashboardStatsDto result = dashboardService.getStats(1L, month);

        assertEquals(new BigDecimal("350.00"),
                result.getCategoryWiseTotal().get("Food"));

        assertEquals(new BigDecimal("100.00"),
                result.getCategoryWiseTotal().get("Transport"));

        assertEquals(2, result.getCategoryWiseTotal().size());
    }

    @Test
    void getStats_shouldReturnZeroTotalsWhenThereAreNoExpenses() {
        String month = "2026-08";

        when(expenseService.getForMonth(1L, month))
                .thenReturn(List.of());

        when(budgetRepository.findByUserIdAndMonth(1L, month))
                .thenReturn(Optional.empty());

        when(expenseRepository.findTop5ByUserIdOrderByExpenseDateDesc(1L))
                .thenReturn(List.of());

        DashboardStatsDto result = dashboardService.getStats(1L, month);

        assertNotNull(result);

        assertEquals(BigDecimal.ZERO, result.getTotalSpent());
        assertEquals(BigDecimal.ZERO, result.getBudgetAmount());
        assertEquals(BigDecimal.ZERO, result.getRemainingBudget());
        assertEquals(0.0, result.getBudgetUsedPercent());
        assertFalse(result.isBudgetExceeded());
        assertEquals(0, result.getExpenseCount());

        assertTrue(result.getCategoryWiseTotal().isEmpty());
        assertTrue(result.getRecentExpenses().isEmpty());
    }
}
