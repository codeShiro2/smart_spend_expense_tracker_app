package com.github.codeShiro2.guvismartspend.controller;

import com.github.codeShiro2.guvismartspend.dto.DashboardStatsDto;
import com.github.codeShiro2.guvismartspend.dto.ExpenseDto;
import com.github.codeShiro2.guvismartspend.services.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DashboardController.class)
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DashboardService dashboardService;


    // =========================
    // GET DASHBOARD STATS
    // =========================

    @Test
    void getStats_shouldReturnDashboardStats_withMonth() throws Exception {

        DashboardStatsDto response = DashboardStatsDto.builder()
                .month("2026-08")
                .totalSpent(new BigDecimal("2500.00"))
                .budgetAmount(new BigDecimal("5000.00"))
                .remainingBudget(new BigDecimal("2500.00"))
                .budgetUsedPercent(50.0)
                .budgetExceeded(false)
                .expenseCount(5L)
                .categoryWiseTotal(Map.of(
                        "Food", new BigDecimal("1500.00"),
                        "Transport", new BigDecimal("1000.00")
                ))
                .recentExpenses(List.of())
                .build();

        when(dashboardService.getStats(1L, "2026-08"))
                .thenReturn(response);

        mockMvc.perform(get("/api/dashboard")
                        .param("userId", "1")
                        .param("month", "2026-08"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.month").value("2026-08"))
                .andExpect(jsonPath("$.totalSpent").value(2500.00))
                .andExpect(jsonPath("$.budgetAmount").value(5000.00))
                .andExpect(jsonPath("$.remainingBudget").value(2500.00))
                .andExpect(jsonPath("$.budgetUsedPercent").value(50.0))
                .andExpect(jsonPath("$.budgetExceeded").value(false))
                .andExpect(jsonPath("$.expenseCount").value(5))
                .andExpect(jsonPath("$.categoryWiseTotal.Food").value(1500.00))
                .andExpect(jsonPath("$.categoryWiseTotal.Transport").value(1000.00))
                .andExpect(jsonPath("$.recentExpenses").isArray());

        verify(dashboardService)
                .getStats(1L, "2026-08");
    }


    @Test
    void getStats_shouldReturnDashboardStats_withoutMonth() throws Exception {

        DashboardStatsDto response = DashboardStatsDto.builder()
                .month(null)
                .totalSpent(new BigDecimal("3000.00"))
                .budgetAmount(new BigDecimal("5000.00"))
                .remainingBudget(new BigDecimal("2000.00"))
                .budgetUsedPercent(60.0)
                .budgetExceeded(false)
                .expenseCount(8L)
                .categoryWiseTotal(Map.of(
                        "Food", new BigDecimal("2000.00"),
                        "Bills", new BigDecimal("1000.00")
                ))
                .recentExpenses(List.of())
                .build();

        when(dashboardService.getStats(1L, null))
                .thenReturn(response);

        mockMvc.perform(get("/api/dashboard")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSpent").value(3000.00))
                .andExpect(jsonPath("$.budgetAmount").value(5000.00))
                .andExpect(jsonPath("$.remainingBudget").value(2000.00))
                .andExpect(jsonPath("$.budgetUsedPercent").value(60.0))
                .andExpect(jsonPath("$.budgetExceeded").value(false))
                .andExpect(jsonPath("$.expenseCount").value(8))
                .andExpect(jsonPath("$.categoryWiseTotal.Food").value(2000.00))
                .andExpect(jsonPath("$.categoryWiseTotal.Bills").value(1000.00));

        verify(dashboardService)
                .getStats(1L, null);
    }


    @Test
    void getStats_shouldReturnExceededBudget() throws Exception {

        DashboardStatsDto response = DashboardStatsDto.builder()
                .month("2026-08")
                .totalSpent(new BigDecimal("6000.00"))
                .budgetAmount(new BigDecimal("5000.00"))
                .remainingBudget(new BigDecimal("-1000.00"))
                .budgetUsedPercent(120.0)
                .budgetExceeded(true)
                .expenseCount(12L)
                .categoryWiseTotal(Map.of(
                        "Food", new BigDecimal("3500.00"),
                        "Shopping", new BigDecimal("2500.00")
                ))
                .recentExpenses(List.of())
                .build();

        when(dashboardService.getStats(1L, "2026-08"))
                .thenReturn(response);

        mockMvc.perform(get("/api/dashboard")
                        .param("userId", "1")
                        .param("month", "2026-08"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.budgetExceeded").value(true))
                .andExpect(jsonPath("$.remainingBudget").value(-1000.00))
                .andExpect(jsonPath("$.budgetUsedPercent").value(120.0));

        verify(dashboardService)
                .getStats(1L, "2026-08");
    }


    @Test
    void getStats_shouldRejectMissingUserId() throws Exception {

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isBadRequest());

        verify(dashboardService, never())
                .getStats(anyLong(), any());
    }


    @Test
    void getStats_shouldRejectInvalidUserId() throws Exception {

        mockMvc.perform(get("/api/dashboard")
                        .param("userId", "abc"))
                .andExpect(status().isBadRequest());

        verify(dashboardService, never())
                .getStats(anyLong(), any());
    }


    @Test
    void getStats_shouldAcceptAnyOptionalMonthValue() throws Exception {

        DashboardStatsDto response = DashboardStatsDto.builder()
                .month("invalid")
                .totalSpent(BigDecimal.ZERO)
                .budgetAmount(BigDecimal.ZERO)
                .remainingBudget(BigDecimal.ZERO)
                .budgetUsedPercent(0.0)
                .budgetExceeded(false)
                .expenseCount(0L)
                .categoryWiseTotal(Map.of())
                .recentExpenses(List.of())
                .build();

        when(dashboardService.getStats(1L, "invalid"))
                .thenReturn(response);

        mockMvc.perform(get("/api/dashboard")
                        .param("userId", "1")
                        .param("month", "invalid"))
                .andExpect(status().isOk());

        verify(dashboardService)
                .getStats(1L, "invalid");
    }
}