package com.github.codeShiro2.guvismartspend.services;

import com.github.codeShiro2.guvismartspend.dto.CategoryDto;
import com.github.codeShiro2.guvismartspend.entity.Category;
import com.github.codeShiro2.guvismartspend.entity.User;
import com.github.codeShiro2.guvismartspend.exception.Exceptions.*;
import com.github.codeShiro2.guvismartspend.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserService userService;

    public CategoryDto create(CategoryDto dto) {
        if (categoryRepository.existsByNameAndUserId(dto.getName(), dto.getUserId())) {
            throw new DuplicateResourceException("Category already exists");
        }
        User user = userService.getUserOrThrow(dto.getUserId());
        Category category = Category.builder().name(dto.getName()).user(user).build();
        return toDto(categoryRepository.save(category));
    }

    public List<CategoryDto> getAll(Long userId) {
        return categoryRepository.findByUserId(userId).stream().map(this::toDto).toList();
    }

    public CategoryDto update(Long id, CategoryDto dto) {
        Category category = getOwned(id, dto.getUserId());
        category.setName(dto.getName());
        return toDto(categoryRepository.save(category));
    }

    public void delete(Long id, Long userId) {
        Category category = getOwned(id, userId);
        categoryRepository.delete(category);
    }

    private Category getOwned(Long id, Long userId) {
        return categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }

    private CategoryDto toDto(Category c) {
        return CategoryDto.builder().id(c.getId()).name(c.getName()).userId(c.getUser().getId()).build();
    }
}
