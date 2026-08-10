package com.github.codeShiro2.guvismartspend.services;

import com.github.codeShiro2.guvismartspend.dto.ExpenseDto;
import com.github.codeShiro2.guvismartspend.entity.Category;
import com.github.codeShiro2.guvismartspend.entity.Expense;
import com.github.codeShiro2.guvismartspend.entity.User;
import com.github.codeShiro2.guvismartspend.exception.Exceptions.ResourceNotFoundException;
import com.github.codeShiro2.guvismartspend.repository.CategoryRepository;
import com.github.codeShiro2.guvismartspend.repository.ExpenseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {
    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private ExpenseService expenseService;

    private User user;
    private Category foodCategory;
    private Category transportCategory;
    private Expense expense;
    private ExpenseDto expenseDto;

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

        expense = Expense.builder()
                .id(1L)
                .user(user)
                .category(foodCategory)
                .amount(new BigDecimal("250.00"))
                .description("Lunch")
                .expenseDate(LocalDate.of(2026, 8, 5))
                .build();

        expenseDto = ExpenseDto.builder()
                .id(1L)
                .userId(1L)
                .categoryId(1L)
                .categoryName("Food")
                .amount(new BigDecimal("250.00"))
                .description("Lunch")
                .expenseDate(LocalDate.of(2026, 8, 5))
                .build();
    }

    @Test
    void create_shouldCreateExpense() {
        when(userService.getUserOrThrow(1L))
                .thenReturn(user);

        when(categoryRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(foodCategory));

        when(expenseRepository.save(any(Expense.class)))
                .thenReturn(expense);

        ExpenseDto result = expenseService.create(expenseDto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(1L, result.getUserId());
        assertEquals(1L, result.getCategoryId());
        assertEquals("Food", result.getCategoryName());
        assertEquals(new BigDecimal("250.00"), result.getAmount());
        assertEquals("Lunch", result.getDescription());
        assertEquals(LocalDate.of(2026, 8, 5), result.getExpenseDate());

        verify(userService).getUserOrThrow(1L);
        verify(categoryRepository).findByIdAndUserId(1L, 1L);
        verify(expenseRepository).save(any(Expense.class));
    }

    @Test
    void create_shouldThrowWhenCategoryNotFound() {
        when(userService.getUserOrThrow(1L))
                .thenReturn(user);

        when(categoryRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> expenseService.create(expenseDto)
        );

        verify(userService).getUserOrThrow(1L);
        verify(categoryRepository).findByIdAndUserId(1L, 1L);
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    void update_shouldUpdateExpense() {
        ExpenseDto updateDto = ExpenseDto.builder()
                .userId(1L)
                .categoryId(2L)
                .amount(new BigDecimal("300.00"))
                .description("Taxi")
                .expenseDate(LocalDate.of(2026, 8, 7))
                .build();

        when(expenseRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(expense));

        when(categoryRepository.findByIdAndUserId(2L, 1L))
                .thenReturn(Optional.of(transportCategory));

        when(expenseRepository.save(expense))
                .thenReturn(expense);

        ExpenseDto result = expenseService.update(1L, updateDto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(1L, result.getUserId());
        assertEquals(2L, result.getCategoryId());
        assertEquals("Transport", result.getCategoryName());
        assertEquals(new BigDecimal("300.00"), result.getAmount());
        assertEquals("Taxi", result.getDescription());
        assertEquals(LocalDate.of(2026, 8, 7), result.getExpenseDate());

        verify(expenseRepository).findByIdAndUserId(1L, 1L);
        verify(categoryRepository).findByIdAndUserId(2L, 1L);
        verify(expenseRepository).save(expense);
    }

    @Test
    void update_shouldThrowWhenExpenseNotFound() {
        when(expenseRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> expenseService.update(1L, expenseDto)
        );

        verify(expenseRepository).findByIdAndUserId(1L, 1L);
        verify(categoryRepository, never()).findByIdAndUserId(anyLong(), anyLong());
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    void update_shouldThrowWhenCategoryNotFound() {
        when(expenseRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(expense));

        when(categoryRepository.findByIdAndUserId(2L, 1L))
                .thenReturn(Optional.empty());

        ExpenseDto updateDto = ExpenseDto.builder()
                .userId(1L)
                .categoryId(2L)
                .amount(new BigDecimal("300.00"))
                .description("Taxi")
                .expenseDate(LocalDate.of(2026, 8, 7))
                .build();

        assertThrows(
                ResourceNotFoundException.class,
                () -> expenseService.update(1L, updateDto)
        );

        verify(expenseRepository).findByIdAndUserId(1L, 1L);
        verify(categoryRepository).findByIdAndUserId(2L, 1L);
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    void delete_shouldDeleteExpense() {
        when(expenseRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(expense));

        expenseService.delete(1L, 1L);

        verify(expenseRepository).findByIdAndUserId(1L, 1L);
        verify(expenseRepository).delete(expense);
    }

    @Test
    void delete_shouldThrowWhenExpenseNotFound() {
        when(expenseRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> expenseService.delete(1L, 1L)
        );

        verify(expenseRepository).findByIdAndUserId(1L, 1L);
        verify(expenseRepository, never()).delete(any(Expense.class));
    }

    @Test
    void getOne_shouldReturnExpense() {
        when(expenseRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(expense));

        ExpenseDto result = expenseService.getOne(1L, 1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(1L, result.getUserId());
        assertEquals(1L, result.getCategoryId());
        assertEquals("Food", result.getCategoryName());
        assertEquals(new BigDecimal("250.00"), result.getAmount());
        assertEquals("Lunch", result.getDescription());

        verify(expenseRepository).findByIdAndUserId(1L, 1L);
    }

    @Test
    void getOne_shouldThrowWhenExpenseNotFound() {
        when(expenseRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> expenseService.getOne(1L, 1L)
        );

        verify(expenseRepository).findByIdAndUserId(1L, 1L);
    }

    @Test
    void search_shouldReturnMappedExpensePage() {
        Page<Expense> expensePage = new PageImpl<>(List.of(expense));

        when(expenseRepository.findAll(
                any(Specification.class),
                any(PageRequest.class)
        )).thenReturn(expensePage);

        Page<ExpenseDto> result = expenseService.search(
                1L,
                "lunch",
                1L,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 8, 31),
                "expenseDate",
                "desc",
                0,
                10
        );

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());

        ExpenseDto resultDto = result.getContent().get(0);

        assertEquals(1L, resultDto.getId());
        assertEquals(1L, resultDto.getUserId());
        assertEquals(1L, resultDto.getCategoryId());
        assertEquals("Food", resultDto.getCategoryName());
        assertEquals(new BigDecimal("250.00"), resultDto.getAmount());

        verify(expenseRepository).findAll(
                any(Specification.class),
                any(PageRequest.class)
        );
    }

    @Test
    void getForMonth_shouldUseCorrectDateRange() {
        String month = "2026-08";

        when(expenseRepository.findByUserIdAndExpenseDateBetween(
                1L,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 8, 31)
        )).thenReturn(List.of(expense));

        List<Expense> result = expenseService.getForMonth(1L, month);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(expense, result.get(0));

        verify(expenseRepository).findByUserIdAndExpenseDateBetween(
                1L,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 8, 31)
        );
    }

    @Test
    void totalForMonth_shouldCalculateTotal() {
        Expense secondExpense = Expense.builder()
                .id(2L)
                .user(user)
                .category(foodCategory)
                .amount(new BigDecimal("150.00"))
                .description("Dinner")
                .expenseDate(LocalDate.of(2026, 8, 10))
                .build();

        when(expenseRepository.findByUserIdAndExpenseDateBetween(
                1L,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 8, 31)
        )).thenReturn(List.of(expense, secondExpense));

        BigDecimal result = expenseService.totalForMonth(1L, "2026-08");

        assertEquals(new BigDecimal("400.00"), result);

        verify(expenseRepository).findByUserIdAndExpenseDateBetween(
                1L,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 8, 31)
        );
    }
}
