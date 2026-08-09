package com.github.codeShiro2.guvismartspend.dto;

import java.time.LocalDateTime;

public record NotificationDTO(
        Long id,
        String type,
        String title,
        String message,
        LocalDateTime createdAt
) {
}