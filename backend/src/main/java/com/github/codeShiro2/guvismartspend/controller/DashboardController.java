package com.github.codeShiro2.guvismartspend.controller;

import com.github.codeShiro2.guvismartspend.dto.DashboardStatsDto;
import com.github.codeShiro2.guvismartspend.services.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<DashboardStatsDto> getStats(@RequestParam Long userId,
                                                        @RequestParam(required = false) String month) {
        return ResponseEntity.ok(dashboardService.getStats(userId, month));
    }
}
