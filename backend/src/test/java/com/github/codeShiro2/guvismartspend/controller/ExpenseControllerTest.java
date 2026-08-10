package com.github.codeShiro2.guvismartspend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.codeShiro2.guvismartspend.dto.ExpenseDto;
import com.github.codeShiro2.guvismartspend.services.ExpenseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ExpenseController.class)
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ExpenseService expenseService;


    // =========================
    // CREATE
    // =========================

    @Test
    void create_shouldReturnCreatedExpense() throws Exception {

        ExpenseDto request = ExpenseDto.builder()
                .userId(1L)
                .categoryId(2L)
                .amount(new BigDecimal("1500.00"))
                .description("Groceries")
                .expenseDate(LocalDate.of(2026, 8, 10))
                .build();

        ExpenseDto response = ExpenseDto.builder()
                .id(1L)
                .userId(1L)
                .categoryId(2L)
                .categoryName("Food")
                .amount(new BigDecimal("1500.00"))
                .description("Groceries")
                .expenseDate(LocalDate.of(2026, 8, 10))
                .build();

        when(expenseService.create(any(ExpenseDto.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.categoryId").value(2))
                .andExpect(jsonPath("$.categoryName").value("Food"))
                .andExpect(jsonPath("$.amount").value(1500.00))
                .andExpect(jsonPath("$.description").value("Groceries"))
                .andExpect(jsonPath("$.expenseDate").value("2026-08-10"));

        verify(expenseService).create(any(ExpenseDto.class));
    }


    @Test
    void create_shouldRejectInvalidRequest() throws Exception {

        ExpenseDto request = ExpenseDto.builder()
                .userId(null)
                .categoryId(null)
                .amount(BigDecimal.ZERO)
                .description("Invalid")
                .expenseDate(null)
                .build();

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(expenseService, never()).create(any(ExpenseDto.class));
    }


    // =========================
    // UPDATE
    // =========================

    @Test
    void update_shouldReturnUpdatedExpense() throws Exception {

        ExpenseDto request = ExpenseDto.builder()
                .userId(1L)
                .categoryId(2L)
                .amount(new BigDecimal("2000.00"))
                .description("Updated groceries")
                .expenseDate(LocalDate.of(2026, 8, 10))
                .build();

        ExpenseDto response = ExpenseDto.builder()
                .id(1L)
                .userId(1L)
                .categoryId(2L)
                .categoryName("Food")
                .amount(new BigDecimal("2000.00"))
                .description("Updated groceries")
                .expenseDate(LocalDate.of(2026, 8, 10))
                .build();

        when(expenseService.update(eq(1L), any(ExpenseDto.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/expenses/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.amount").value(2000.00))
                .andExpect(jsonPath("$.description").value("Updated groceries"));

        verify(expenseService)
                .update(eq(1L), any(ExpenseDto.class));
    }


    @Test
    void update_shouldRejectInvalidRequest() throws Exception {

        ExpenseDto request = ExpenseDto.builder()
                .userId(null)
                .categoryId(null)
                .amount(BigDecimal.ZERO)
                .expenseDate(null)
                .build();

        mockMvc.perform(put("/api/expenses/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(expenseService, never())
                .update(anyLong(), any(ExpenseDto.class));
    }


    @Test
    void update_shouldRejectInvalidId() throws Exception {

        ExpenseDto request = ExpenseDto.builder()
                .userId(1L)
                .categoryId(2L)
                .amount(new BigDecimal("100.00"))
                .expenseDate(LocalDate.of(2026, 8, 10))
                .build();

        mockMvc.perform(put("/api/expenses/abc")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(expenseService, never())
                .update(anyLong(), any(ExpenseDto.class));
    }


    // =========================
    // DELETE
    // =========================

    @Test
    void delete_shouldReturnNoContent() throws Exception {

        doNothing().when(expenseService)
                .delete(1L, 1L);

        mockMvc.perform(delete("/api/expenses/1")
                        .param("userId", "1"))
                .andExpect(status().isNoContent());

        verify(expenseService).delete(1L, 1L);
    }


    @Test
    void delete_shouldRejectMissingUserId() throws Exception {

        mockMvc.perform(delete("/api/expenses/1"))
                .andExpect(status().isBadRequest());

        verify(expenseService, never())
                .delete(anyLong(), anyLong());
    }


    @Test
    void delete_shouldRejectInvalidId() throws Exception {

        mockMvc.perform(delete("/api/expenses/abc")
                        .param("userId", "1"))
                .andExpect(status().isBadRequest());

        verify(expenseService, never())
                .delete(anyLong(), anyLong());
    }


    // =========================
    // GET ONE
    // =========================

    @Test
    void getOne_shouldReturnExpense() throws Exception {

        ExpenseDto response = ExpenseDto.builder()
                .id(1L)
                .userId(1L)
                .categoryId(2L)
                .categoryName("Food")
                .amount(new BigDecimal("750.00"))
                .description("Dinner")
                .expenseDate(LocalDate.of(2026, 8, 10))
                .build();

        when(expenseService.getOne(1L, 1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/expenses/1")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.categoryId").value(2))
                .andExpect(jsonPath("$.categoryName").value("Food"))
                .andExpect(jsonPath("$.amount").value(750.00))
                .andExpect(jsonPath("$.description").value("Dinner"))
                .andExpect(jsonPath("$.expenseDate").value("2026-08-10"));

        verify(expenseService).getOne(1L, 1L);
    }


    @Test
    void getOne_shouldRejectMissingUserId() throws Exception {

        mockMvc.perform(get("/api/expenses/1"))
                .andExpect(status().isBadRequest());

        verify(expenseService, never())
                .getOne(anyLong(), anyLong());
    }


    @Test
    void getOne_shouldRejectInvalidId() throws Exception {

        mockMvc.perform(get("/api/expenses/abc")
                        .param("userId", "1"))
                .andExpect(status().isBadRequest());

        verify(expenseService, never())
                .getOne(anyLong(), anyLong());
    }


    // =========================
    // SEARCH
    // =========================

    @Test
    void search_shouldPassAllParametersToService() throws Exception {

        ExpenseDto expense = ExpenseDto.builder()
                .id(1L)
                .userId(1L)
                .categoryId(2L)
                .categoryName("Food")
                .amount(new BigDecimal("500.00"))
                .description("Lunch")
                .expenseDate(LocalDate.of(2026, 8, 5))
                .build();

        PageImpl<ExpenseDto> response = new PageImpl<>(
                List.of(expense),
                PageRequest.of(1, 5),
                6
        );

        when(expenseService.search(
                eq(1L),
                eq("lunch"),
                eq(2L),
                eq(LocalDate.of(2026, 8, 1)),
                eq(LocalDate.of(2026, 8, 31)),
                eq("amount"),
                eq("asc"),
                eq(1),
                eq(5)
        )).thenReturn(response);

        mockMvc.perform(get("/api/expenses")
                        .param("userId", "1")
                        .param("keyword", "lunch")
                        .param("categoryId", "2")
                        .param("startDate", "2026-08-01")
                        .param("endDate", "2026-08-31")
                        .param("sortBy", "amount")
                        .param("direction", "asc")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].description").value("Lunch"))
                .andExpect(jsonPath("$.totalElements").value(6))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.number").value(1));

        verify(expenseService).search(
                1L,
                "lunch",
                2L,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 8, 31),
                "amount",
                "asc",
                1,
                5
        );
    }


    @Test
    void search_shouldUseDefaultValues() throws Exception {

        PageImpl<ExpenseDto> response = new PageImpl<>(List.of());

        when(expenseService.search(
                eq(1L),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("expenseDate"),
                eq("desc"),
                eq(0),
                eq(10)
        )).thenReturn(response);

        mockMvc.perform(get("/api/expenses")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(0));

        verify(expenseService).search(
                1L,
                null,
                null,
                null,
                null,
                "expenseDate",
                "desc",
                0,
                10
        );
    }


    @Test
    void search_shouldRejectMissingUserId() throws Exception {

        mockMvc.perform(get("/api/expenses"))
                .andExpect(status().isBadRequest());

        verify(expenseService, never()).search(
                anyLong(),
                any(),
                any(),
                any(),
                any(),
                anyString(),
                anyString(),
                anyInt(),
                anyInt()
        );
    }


    @Test
    void search_shouldRejectInvalidUserId() throws Exception {

        mockMvc.perform(get("/api/expenses")
                        .param("userId", "abc"))
                .andExpect(status().isBadRequest());

        verify(expenseService, never()).search(
                anyLong(),
                any(),
                any(),
                any(),
                any(),
                anyString(),
                anyString(),
                anyInt(),
                anyInt()
        );
    }


    @Test
    void search_shouldRejectInvalidDate() throws Exception {

        mockMvc.perform(get("/api/expenses")
                        .param("userId", "1")
                        .param("startDate", "not-a-date"))
                .andExpect(status().isBadRequest());

        verify(expenseService, never()).search(
                anyLong(),
                any(),
                any(),
                any(),
                any(),
                anyString(),
                anyString(),
                anyInt(),
                anyInt()
        );
    }


    @Test
    void search_shouldRejectInvalidPage() throws Exception {

        mockMvc.perform(get("/api/expenses")
                        .param("userId", "1")
                        .param("page", "abc"))
                .andExpect(status().isBadRequest());

        verify(expenseService, never()).search(
                anyLong(),
                any(),
                any(),
                any(),
                any(),
                anyString(),
                anyString(),
                anyInt(),
                anyInt()
        );
    }
}