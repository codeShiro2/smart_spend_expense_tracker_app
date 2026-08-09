package com.github.codeShiro2.guvismartspend.services;

import com.github.codeShiro2.guvismartspend.dto.ExpenseDto;
import com.github.codeShiro2.guvismartspend.entity.Category;
import com.github.codeShiro2.guvismartspend.entity.Expense;
import com.github.codeShiro2.guvismartspend.entity.User;
import com.github.codeShiro2.guvismartspend.exception.Exceptions.*;
import com.github.codeShiro2.guvismartspend.repository.CategoryRepository;
import com.github.codeShiro2.guvismartspend.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final UserService userService;
//    private final NotificationService notificationService;

    public ExpenseDto create(ExpenseDto dto) {
        User user = userService.getUserOrThrow(dto.getUserId());
        Category category = categoryRepository.findByIdAndUserId(dto.getCategoryId(), dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + dto.getCategoryId()));
        Expense expense = Expense.builder()
                .user(user).category(category).amount(dto.getAmount())
                .description(dto.getDescription()).expenseDate(dto.getExpenseDate()).build();
//        notificationService.checkBudgetAlert(user, expense.getExpenseDate());
        return toDto(expenseRepository.save(expense));
    }

    public ExpenseDto update(Long id, ExpenseDto dto) {
        Expense expense = getOwned(id, dto.getUserId());
        Category category = categoryRepository.findByIdAndUserId(dto.getCategoryId(), dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + dto.getCategoryId()));
        expense.setCategory(category);
        expense.setAmount(dto.getAmount());
        expense.setDescription(dto.getDescription());
        expense.setExpenseDate(dto.getExpenseDate());
        return toDto(expenseRepository.save(expense));
    }

    public void delete(Long id, Long userId) {
        expenseRepository.delete(getOwned(id, userId));
    }

    public ExpenseDto getOne(Long id, Long userId) {
        return toDto(getOwned(id, userId));
    }

    public Page<ExpenseDto> search(Long userId, String keyword, Long categoryId,
                                    LocalDate startDate, LocalDate endDate,
                                    String sortBy, String direction, int page, int size) {
        Specification<Expense> spec = (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
        if (keyword != null && !keyword.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("description")), "%" + keyword.toLowerCase() + "%"));
        }
        if (categoryId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId));
        }
        if (startDate != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("expenseDate"), startDate));
        }
        if (endDate != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("expenseDate"), endDate));
        }
        String sortField = (sortBy == null || sortBy.isBlank()) ? "expenseDate" : sortBy;
        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sortField));
        return expenseRepository.findAll(spec, pageable).map(this::toDto);
    }

    public List<Expense> getForMonth(Long userId, String month) {
        LocalDate start = LocalDate.parse(month + "-01");
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        return expenseRepository.findByUserIdAndExpenseDateBetween(userId, start, end);
    }

    public BigDecimal totalForMonth(Long userId, String month) {
        return getForMonth(userId, month).stream().map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Expense getOwned(Long id, Long userId) {
        return expenseRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found: " + id));
    }

    ExpenseDto toDto(Expense e) {
        return ExpenseDto.builder().id(e.getId()).userId(e.getUser().getId())
                .categoryId(e.getCategory().getId()).categoryName(e.getCategory().getName())
                .amount(e.getAmount()).description(e.getDescription()).expenseDate(e.getExpenseDate()).build();
    }
}
