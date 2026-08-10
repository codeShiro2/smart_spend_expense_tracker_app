package com.github.codeShiro2.guvismartspend.services;

import com.github.codeShiro2.guvismartspend.dto.CategoryDto;
import com.github.codeShiro2.guvismartspend.entity.Category;
import com.github.codeShiro2.guvismartspend.entity.User;
import com.github.codeShiro2.guvismartspend.exception.Exceptions.DuplicateResourceException;
import com.github.codeShiro2.guvismartspend.exception.Exceptions.ResourceNotFoundException;
import com.github.codeShiro2.guvismartspend.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {
    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private CategoryService categoryService;

    private User user;
    private Category category;
    private CategoryDto categoryDto;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .build();

        category = Category.builder()
                .id(1L)
                .name("Food")
                .user(user)
                .build();

        categoryDto = CategoryDto.builder()
                .id(1L)
                .name("Food")
                .userId(1L)
                .build();
    }

    @Test
    void create_shouldCreateCategory() {
        when(categoryRepository.existsByNameAndUserId("Food", 1L))
                .thenReturn(false);

        when(userService.getUserOrThrow(1L))
                .thenReturn(user);

        when(categoryRepository.save(any(Category.class)))
                .thenReturn(category);

        CategoryDto result = categoryService.create(categoryDto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Food", result.getName());
        assertEquals(1L, result.getUserId());

        verify(categoryRepository).existsByNameAndUserId("Food", 1L);
        verify(userService).getUserOrThrow(1L);
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void create_shouldThrowWhenCategoryAlreadyExists() {
        when(categoryRepository.existsByNameAndUserId("Food", 1L))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> categoryService.create(categoryDto)
        );

        verify(categoryRepository).existsByNameAndUserId("Food", 1L);
        verify(userService, never()).getUserOrThrow(anyLong());
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void getAll_shouldReturnCategoriesForUser() {
        when(categoryRepository.findByUserId(1L))
                .thenReturn(List.of(category));

        List<CategoryDto> result = categoryService.getAll(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("Food", result.get(0).getName());
        assertEquals(1L, result.get(0).getUserId());

        verify(categoryRepository).findByUserId(1L);
    }

    @Test
    void update_shouldUpdateCategory() {
        CategoryDto updateDto = CategoryDto.builder()
                .name("Groceries")
                .userId(1L)
                .build();

        category.setName("Groceries");

        when(categoryRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(category));

        when(categoryRepository.save(category))
                .thenReturn(category);

        CategoryDto result = categoryService.update(1L, updateDto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Groceries", result.getName());
        assertEquals(1L, result.getUserId());

        verify(categoryRepository).findByIdAndUserId(1L, 1L);
        verify(categoryRepository).save(category);
    }

    @Test
    void update_shouldThrowWhenCategoryNotFound() {
        CategoryDto updateDto = CategoryDto.builder()
                .name("Groceries")
                .userId(1L)
                .build();

        when(categoryRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.update(1L, updateDto)
        );

        verify(categoryRepository).findByIdAndUserId(1L, 1L);
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void delete_shouldDeleteCategory() {
        when(categoryRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(category));

        categoryService.delete(1L, 1L);

        verify(categoryRepository).findByIdAndUserId(1L, 1L);
        verify(categoryRepository).delete(category);
    }

    @Test
    void delete_shouldThrowWhenCategoryNotFound() {
        when(categoryRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.delete(1L, 1L)
        );

        verify(categoryRepository).findByIdAndUserId(1L, 1L);
        verify(categoryRepository, never()).delete(any(Category.class));
    }
}
