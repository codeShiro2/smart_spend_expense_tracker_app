package com.github.codeShiro2.guvismartspend.repository;

import com.github.codeShiro2.guvismartspend.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
    Optional<Budget> findByUserIdAndMonth(Long userId, String month);
    List<Budget> findByUserId(Long userId);
}
