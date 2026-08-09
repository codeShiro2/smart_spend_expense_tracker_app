package com.github.codeShiro2.guvismartspend.controller;

import com.github.codeShiro2.guvismartspend.dto.BudgetDto;
import com.github.codeShiro2.guvismartspend.services.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {
    private final BudgetService budgetService;

    @PostMapping
    public ResponseEntity<BudgetDto> setBudget(@Valid @RequestBody BudgetDto dto) {
        return ResponseEntity.ok(budgetService.setBudget(dto));
    }

    @GetMapping
    public ResponseEntity<List<BudgetDto>> getAll(@RequestParam Long userId) {
        return ResponseEntity.ok(budgetService.getAll(userId));
    }

    @GetMapping("/{month}")
    public ResponseEntity<BudgetDto> getForMonth(@PathVariable String month, @RequestParam Long userId) {
        return ResponseEntity.ok(budgetService.getForMonth(userId, month));
    }

    @GetMapping("/{month}/alert")
    public ResponseEntity<Map<String, Object>> checkAlert(@PathVariable String month, @RequestParam Long userId) {
        return ResponseEntity.ok(budgetService.checkAlert(userId, month));
    }
}
