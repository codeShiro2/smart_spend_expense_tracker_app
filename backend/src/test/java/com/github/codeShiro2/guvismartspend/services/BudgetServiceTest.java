package com.github.codeShiro2.guvismartspend.services;

import com.github.codeShiro2.guvismartspend.dto.BudgetDto;
import com.github.codeShiro2.guvismartspend.entity.Budget;
import com.github.codeShiro2.guvismartspend.entity.User;
import com.github.codeShiro2.guvismartspend.exception.Exceptions.ResourceNotFoundException;
import com.github.codeShiro2.guvismartspend.repository.BudgetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private UserService userService;

    @Mock
    private ExpenseService expenseService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private BudgetService budgetService;

    private User user;

    @BeforeEach
    void setUp() {

        user = new User();
        user.setId(1L);
        user.setName("John");
        user.setEmail("john@example.com");
    }


    // =========================================================
    // SET BUDGET
    // =========================================================

    @Test
    void setBudget_shouldCreateNewBudget_whenNoBudgetExists() {

        BudgetDto dto = BudgetDto.builder()
                .userId(1L)
                .month("2026-08")
                .amount(new BigDecimal("5000.00"))
                .build();

        Budget savedBudget = Budget.builder()
                .id(1L)
                .user(user)
                .month("2026-08")
                .amount(new BigDecimal("5000.00"))
                .build();

        when(userService.getUserOrThrow(1L))
                .thenReturn(user);

        when(budgetRepository.findByUserIdAndMonth(1L, "2026-08"))
                .thenReturn(Optional.empty());

        when(budgetRepository.save(any(Budget.class)))
                .thenReturn(savedBudget);

        BudgetDto result = budgetService.setBudget(dto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUserId()).isEqualTo(1L);
        assertThat(result.getMonth()).isEqualTo("2026-08");
        assertThat(result.getAmount())
                .isEqualByComparingTo("5000.00");

        verify(userService).getUserOrThrow(1L);
        verify(budgetRepository)
                .findByUserIdAndMonth(1L, "2026-08");
        verify(budgetRepository)
                .save(any(Budget.class));
    }


    @Test
    void setBudget_shouldUpdateExistingBudget() {

        BudgetDto dto = BudgetDto.builder()
                .userId(1L)
                .month("2026-08")
                .amount(new BigDecimal("7000.00"))
                .build();

        Budget existingBudget = Budget.builder()
                .id(10L)
                .user(user)
                .month("2026-08")
                .amount(new BigDecimal("5000.00"))
                .build();

        Budget savedBudget = Budget.builder()
                .id(10L)
                .user(user)
                .month("2026-08")
                .amount(new BigDecimal("7000.00"))
                .build();

        when(userService.getUserOrThrow(1L))
                .thenReturn(user);

        when(budgetRepository.findByUserIdAndMonth(1L, "2026-08"))
                .thenReturn(Optional.of(existingBudget));

        when(budgetRepository.save(existingBudget))
                .thenReturn(savedBudget);

        BudgetDto result = budgetService.setBudget(dto);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getAmount())
                .isEqualByComparingTo("7000.00");

        assertThat(existingBudget.getAmount())
                .isEqualByComparingTo("7000.00");

        verify(userService).getUserOrThrow(1L);
        verify(budgetRepository)
                .findByUserIdAndMonth(1L, "2026-08");
        verify(budgetRepository).save(existingBudget);
    }


    // =========================================================
    // GET ALL
    // =========================================================

    @Test
    void getAll_shouldReturnMappedBudgetDtos() {

        Budget budget1 = Budget.builder()
                .id(1L)
                .user(user)
                .month("2026-07")
                .amount(new BigDecimal("4000.00"))
                .build();

        Budget budget2 = Budget.builder()
                .id(2L)
                .user(user)
                .month("2026-08")
                .amount(new BigDecimal("5000.00"))
                .build();

        when(budgetRepository.findByUserId(1L))
                .thenReturn(List.of(budget1, budget2));

        List<BudgetDto> result = budgetService.getAll(1L);

        assertThat(result).hasSize(2);

        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(0).getUserId()).isEqualTo(1L);
        assertThat(result.get(0).getMonth()).isEqualTo("2026-07");
        assertThat(result.get(0).getAmount())
                .isEqualByComparingTo("4000.00");

        assertThat(result.get(1).getId()).isEqualTo(2L);
        assertThat(result.get(1).getUserId()).isEqualTo(1L);
        assertThat(result.get(1).getMonth()).isEqualTo("2026-08");
        assertThat(result.get(1).getAmount())
                .isEqualByComparingTo("5000.00");

        verify(budgetRepository).findByUserId(1L);
    }


    @Test
    void getAll_shouldReturnEmptyList_whenNoBudgetsExist() {

        when(budgetRepository.findByUserId(1L))
                .thenReturn(List.of());

        List<BudgetDto> result = budgetService.getAll(1L);

        assertThat(result).isEmpty();

        verify(budgetRepository).findByUserId(1L);
    }


    // =========================================================
    // GET FOR MONTH
    // =========================================================

    @Test
    void getForMonth_shouldReturnBudget() {

        Budget budget = Budget.builder()
                .id(1L)
                .user(user)
                .month("2026-08")
                .amount(new BigDecimal("5000.00"))
                .build();

        when(budgetRepository.findByUserIdAndMonth(1L, "2026-08"))
                .thenReturn(Optional.of(budget));

        BudgetDto result =
                budgetService.getForMonth(1L, "2026-08");

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUserId()).isEqualTo(1L);
        assertThat(result.getMonth()).isEqualTo("2026-08");
        assertThat(result.getAmount())
                .isEqualByComparingTo("5000.00");

        verify(budgetRepository)
                .findByUserIdAndMonth(1L, "2026-08");
    }


    @Test
    void getForMonth_shouldThrowException_whenBudgetDoesNotExist() {

        when(budgetRepository.findByUserIdAndMonth(1L, "2026-08"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                budgetService.getForMonth(1L, "2026-08"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("No budget set for 2026-08");

        verify(budgetRepository)
                .findByUserIdAndMonth(1L, "2026-08");
    }


    // =========================================================
    // CHECK ALERT - EXCEEDED
    // =========================================================

    @Test
    void checkAlert_shouldDetectExceededBudget_andSendNotification() {

        when(expenseService.totalForMonth(1L, "2026-08"))
                .thenReturn(new BigDecimal("6000.00"));

        Budget budget = Budget.builder()
                .id(1L)
                .user(user)
                .month("2026-08")
                .amount(new BigDecimal("5000.00"))
                .build();

        when(budgetRepository.findByUserIdAndMonth(1L, "2026-08"))
                .thenReturn(Optional.of(budget));

        when(userService.getUserOrThrow(1L))
                .thenReturn(user);

        Map<String, Object> result =
                budgetService.checkAlert(1L, "2026-08");

        assertThat(result.get("month"))
                .isEqualTo("2026-08");

        assertThat(result.get("totalSpent"))
                .isEqualTo(new BigDecimal("6000.00"));

        assertThat(result.get("budgetAmount"))
                .isEqualTo(new BigDecimal("5000.00"));

        assertThat(result.get("exceeded"))
                .isEqualTo(true);

        assertThat(result.get("nearLimit"))
                .isEqualTo(false);

        assertThat(result.get("message"))
                .isEqualTo("Budget exceeded for 2026-08!");

        verify(notificationService).sendToUser(
                user,
                "BUDGET_EXCEEDED",
                "Budget Exceeded",
                "Your budget for 2026-08 has been exceeded!"
        );
    }


    // =========================================================
    // CHECK ALERT - NEAR LIMIT
    // =========================================================

    @Test
    void checkAlert_shouldDetectNearLimit_andSendNotification() {

        when(expenseService.totalForMonth(1L, "2026-08"))
                .thenReturn(new BigDecimal("4500.00"));

        Budget budget = Budget.builder()
                .id(1L)
                .user(user)
                .month("2026-08")
                .amount(new BigDecimal("5000.00"))
                .build();

        when(budgetRepository.findByUserIdAndMonth(1L, "2026-08"))
                .thenReturn(Optional.of(budget));

        when(userService.getUserOrThrow(1L))
                .thenReturn(user);

        Map<String, Object> result =
                budgetService.checkAlert(1L, "2026-08");

        assertThat(result.get("exceeded"))
                .isEqualTo(false);

        assertThat(result.get("nearLimit"))
                .isEqualTo(true);

        assertThat(result.get("message"))
                .isEqualTo(
                        "You are close to your budget limit for 2026-08"
                );

        verify(notificationService).sendToUser(
                user,
                "BUDGET_NEAR_LIMIT",
                "Budget Near Limit",
                "You are close to your budget limit for 2026-08."
        );
    }


    // =========================================================
    // CHECK ALERT - UNDER CONTROL
    // =========================================================

    @Test
    void checkAlert_shouldReportUnderControl_whenSpendingIsBelowLimit() {

        when(expenseService.totalForMonth(1L, "2026-08"))
                .thenReturn(new BigDecimal("3000.00"));

        Budget budget = Budget.builder()
                .id(1L)
                .user(user)
                .month("2026-08")
                .amount(new BigDecimal("5000.00"))
                .build();

        when(budgetRepository.findByUserIdAndMonth(1L, "2026-08"))
                .thenReturn(Optional.of(budget));

        when(userService.getUserOrThrow(1L))
                .thenReturn(user);

        Map<String, Object> result =
                budgetService.checkAlert(1L, "2026-08");

        assertThat(result.get("exceeded"))
                .isEqualTo(false);

        assertThat(result.get("nearLimit"))
                .isEqualTo(false);

        assertThat(result.get("message"))
                .isEqualTo("Budget is under control");

        verify(notificationService, never())
                .sendToUser(
                        any(),
                        anyString(),
                        anyString(),
                        anyString()
                );
    }


    // =========================================================
    // CHECK ALERT - NO BUDGET
    // =========================================================

    @Test
    void checkAlert_shouldReturnZeroBudget_whenNoBudgetExists() {

        when(expenseService.totalForMonth(1L, "2026-08"))
                .thenReturn(new BigDecimal("2000.00"));

        when(budgetRepository.findByUserIdAndMonth(1L, "2026-08"))
                .thenReturn(Optional.empty());

        when(userService.getUserOrThrow(1L))
                .thenReturn(user);

        Map<String, Object> result =
                budgetService.checkAlert(1L, "2026-08");

        assertThat(result.get("budgetAmount"))
                .isEqualTo(BigDecimal.ZERO);

        assertThat(result.get("exceeded"))
                .isEqualTo(false);

        assertThat(result.get("nearLimit"))
                .isEqualTo(false);

        assertThat(result.get("message"))
                .isEqualTo("Budget is under control");

        verify(notificationService, never())
                .sendToUser(
                        any(),
                        anyString(),
                        anyString(),
                        anyString()
                );
    }


    // =========================================================
    // CHECK ALERT - EXACTLY 90%
    // =========================================================

    @Test
    void checkAlert_shouldBeNearLimit_atExactly90Percent() {

        when(expenseService.totalForMonth(1L, "2026-08"))
                .thenReturn(new BigDecimal("4500.00"));

        Budget budget = Budget.builder()
                .id(1L)
                .user(user)
                .month("2026-08")
                .amount(new BigDecimal("5000.00"))
                .build();

        when(budgetRepository.findByUserIdAndMonth(1L, "2026-08"))
                .thenReturn(Optional.of(budget));

        when(userService.getUserOrThrow(1L))
                .thenReturn(user);

        Map<String, Object> result =
                budgetService.checkAlert(1L, "2026-08");

        assertThat(result.get("nearLimit"))
                .isEqualTo(true);

        verify(notificationService).sendToUser(
                user,
                "BUDGET_NEAR_LIMIT",
                "Budget Near Limit",
                "You are close to your budget limit for 2026-08."
        );
    }


    // =========================================================
    // CHECK ALERT - ZERO BUDGET
    // =========================================================

    @Test
    void checkAlert_shouldNotTriggerAlert_whenBudgetIsZero() {

        when(expenseService.totalForMonth(1L, "2026-08"))
                .thenReturn(new BigDecimal("5000.00"));

        Budget budget = Budget.builder()
                .id(1L)
                .user(user)
                .month("2026-08")
                .amount(BigDecimal.ZERO)
                .build();

        when(budgetRepository.findByUserIdAndMonth(1L, "2026-08"))
                .thenReturn(Optional.of(budget));

        when(userService.getUserOrThrow(1L))
                .thenReturn(user);

        Map<String, Object> result =
                budgetService.checkAlert(1L, "2026-08");

        assertThat(result.get("exceeded"))
                .isEqualTo(false);

        assertThat(result.get("nearLimit"))
                .isEqualTo(false);

        assertThat(result.get("message"))
                .isEqualTo("Budget is under control");

        verify(notificationService, never())
                .sendToUser(
                        any(),
                        anyString(),
                        anyString(),
                        anyString()
                );
    }
}