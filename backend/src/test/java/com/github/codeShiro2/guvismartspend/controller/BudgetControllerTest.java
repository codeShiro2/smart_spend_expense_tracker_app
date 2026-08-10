package com.github.codeShiro2.guvismartspend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.codeShiro2.guvismartspend.controller.BudgetController;
import com.github.codeShiro2.guvismartspend.dto.BudgetDto;
import com.github.codeShiro2.guvismartspend.services.BudgetService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BudgetController.class)
class BudgetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BudgetService budgetService;


    // =========================
    // SET BUDGET
    // =========================

    @Test
    void setBudget_shouldReturnBudget() throws Exception {

        BudgetDto request = BudgetDto.builder()
                .userId(1L)
                .month("2026-08")
                .amount(new BigDecimal("5000.00"))
                .build();

        BudgetDto response = BudgetDto.builder()
                .id(1L)
                .userId(1L)
                .month("2026-08")
                .amount(new BigDecimal("5000.00"))
                .build();

        when(budgetService.setBudget(any(BudgetDto.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/budgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.month").value("2026-08"))
                .andExpect(jsonPath("$.amount").value(5000.00));

        verify(budgetService).setBudget(any(BudgetDto.class));
    }


    @Test
    void setBudget_shouldRejectInvalidRequest() throws Exception {

        BudgetDto request = new BudgetDto();
        request.setUserId(null);
        request.setMonth("");
        request.setAmount(BigDecimal.ZERO);

        mockMvc.perform(post("/api/budgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(budgetService, never()).setBudget(any(BudgetDto.class));
    }


    @Test
    void setBudget_shouldRejectMissingRequestBody() throws Exception {

        mockMvc.perform(post("/api/budgets")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verify(budgetService, never()).setBudget(any(BudgetDto.class));
    }


    // =========================
    // GET ALL BUDGETS
    // =========================

    @Test
    void getAll_shouldReturnBudgets() throws Exception {

        BudgetDto budget1 = BudgetDto.builder()
                .id(1L)
                .userId(1L)
                .month("2026-07")
                .amount(new BigDecimal("4000.00"))
                .build();

        BudgetDto budget2 = BudgetDto.builder()
                .id(2L)
                .userId(1L)
                .month("2026-08")
                .amount(new BigDecimal("5000.00"))
                .build();

        when(budgetService.getAll(1L))
                .thenReturn(List.of(budget1, budget2));

        mockMvc.perform(get("/api/budgets")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].month").value("2026-07"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].month").value("2026-08"));

        verify(budgetService).getAll(1L);
    }


    @Test
    void getAll_shouldReturnEmptyList_whenNoBudgetsExist() throws Exception {

        when(budgetService.getAll(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/budgets")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(budgetService).getAll(1L);
    }


    @Test
    void getAll_shouldRejectMissingUserId() throws Exception {

        mockMvc.perform(get("/api/budgets"))
                .andExpect(status().isBadRequest());

        verify(budgetService, never()).getAll(anyLong());
    }


    @Test
    void getAll_shouldRejectInvalidUserId() throws Exception {

        mockMvc.perform(get("/api/budgets")
                        .param("userId", "abc"))
                .andExpect(status().isBadRequest());

        verify(budgetService, never()).getAll(anyLong());
    }


    // =========================
    // GET BUDGET FOR MONTH
    // =========================

    @Test
    void getForMonth_shouldReturnBudget() throws Exception {

        BudgetDto response = BudgetDto.builder()
                .id(1L)
                .userId(1L)
                .month("2026-08")
                .amount(new BigDecimal("5000.00"))
                .build();

        when(budgetService.getForMonth(1L, "2026-08"))
                .thenReturn(response);

        mockMvc.perform(get("/api/budgets/2026-08")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.month").value("2026-08"))
                .andExpect(jsonPath("$.amount").value(5000.00));

        verify(budgetService).getForMonth(1L, "2026-08");
    }


    @Test
    void getForMonth_shouldRejectMissingUserId() throws Exception {

        mockMvc.perform(get("/api/budgets/2026-08"))
                .andExpect(status().isBadRequest());

        verify(budgetService, never())
                .getForMonth(anyLong(), anyString());
    }


    @Test
    void getForMonth_shouldRejectInvalidUserId() throws Exception {

        mockMvc.perform(get("/api/budgets/2026-08")
                        .param("userId", "abc"))
                .andExpect(status().isBadRequest());

        verify(budgetService, never())
                .getForMonth(anyLong(), anyString());
    }


    // =========================
    // CHECK ALERT
    // =========================

    @Test
    void checkAlert_shouldReturnAlertData() throws Exception {

        Map<String, Object> response = Map.of(
                "alert", true,
                "message", "Budget exceeded"
        );

        when(budgetService.checkAlert(1L, "2026-08"))
                .thenReturn(response);

        mockMvc.perform(get("/api/budgets/2026-08/alert")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alert").value(true))
                .andExpect(jsonPath("$.message").value("Budget exceeded"));

        verify(budgetService).checkAlert(1L, "2026-08");
    }


    @Test
    void checkAlert_shouldReturnNoAlert() throws Exception {

        Map<String, Object> response = Map.of(
                "alert", false,
                "message", "Budget is within limit"
        );

        when(budgetService.checkAlert(1L, "2026-08"))
                .thenReturn(response);

        mockMvc.perform(get("/api/budgets/2026-08/alert")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alert").value(false))
                .andExpect(jsonPath("$.message").value("Budget is within limit"));

        verify(budgetService).checkAlert(1L, "2026-08");
    }


    @Test
    void checkAlert_shouldRejectMissingUserId() throws Exception {

        mockMvc.perform(get("/api/budgets/2026-08/alert"))
                .andExpect(status().isBadRequest());

        verify(budgetService, never())
                .checkAlert(anyLong(), anyString());
    }
}