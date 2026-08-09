package com.github.codeShiro2.guvismartspend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CategoryDto {
    private Long id;
    @NotBlank private String name;
    @NotNull private Long userId;
}
