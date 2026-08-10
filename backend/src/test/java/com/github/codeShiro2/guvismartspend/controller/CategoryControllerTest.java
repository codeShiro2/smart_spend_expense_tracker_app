package com.github.codeShiro2.guvismartspend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.codeShiro2.guvismartspend.controller.CategoryController;
import com.github.codeShiro2.guvismartspend.dto.CategoryDto;
import com.github.codeShiro2.guvismartspend.services.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CategoryService categoryService;


    // =========================
    // CREATE
    // =========================

    @Test
    void create_shouldReturnCreatedCategory() throws Exception {

        CategoryDto request = CategoryDto.builder()
                .name("Food")
                .userId(1L)
                .build();

        CategoryDto response = CategoryDto.builder()
                .id(1L)
                .name("Food")
                .userId(1L)
                .build();

        when(categoryService.create(any(CategoryDto.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Food"))
                .andExpect(jsonPath("$.userId").value(1));

        verify(categoryService).create(any(CategoryDto.class));
    }


    @Test
    void create_shouldRejectInvalidRequest() throws Exception {

        CategoryDto request = CategoryDto.builder()
                .name("")
                .userId(null)
                .build();

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(categoryService, never()).create(any(CategoryDto.class));
    }


    // =========================
    // GET ALL
    // =========================

    @Test
    void getAll_shouldReturnCategories() throws Exception {

        CategoryDto category1 = CategoryDto.builder()
                .id(1L)
                .name("Food")
                .userId(1L)
                .build();

        CategoryDto category2 = CategoryDto.builder()
                .id(2L)
                .name("Transport")
                .userId(1L)
                .build();

        when(categoryService.getAll(1L))
                .thenReturn(List.of(category1, category2));

        mockMvc.perform(get("/api/categories")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Food"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Transport"));

        verify(categoryService).getAll(1L);
    }


    @Test
    void getAll_shouldReturnEmptyList_whenNoCategoriesExist() throws Exception {

        when(categoryService.getAll(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/categories")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(categoryService).getAll(1L);
    }


    @Test
    void getAll_shouldRejectMissingUserId() throws Exception {

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isBadRequest());

        verify(categoryService, never()).getAll(anyLong());
    }


    @Test
    void getAll_shouldRejectInvalidUserId() throws Exception {

        mockMvc.perform(get("/api/categories")
                        .param("userId", "abc"))
                .andExpect(status().isBadRequest());

        verify(categoryService, never()).getAll(anyLong());
    }


    // =========================
    // UPDATE
    // =========================

    @Test
    void update_shouldReturnUpdatedCategory() throws Exception {

        CategoryDto request = CategoryDto.builder()
                .name("Groceries")
                .userId(1L)
                .build();

        CategoryDto response = CategoryDto.builder()
                .id(1L)
                .name("Groceries")
                .userId(1L)
                .build();

        when(categoryService.update(eq(1L), any(CategoryDto.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Groceries"))
                .andExpect(jsonPath("$.userId").value(1));

        verify(categoryService)
                .update(eq(1L), any(CategoryDto.class));
    }


    @Test
    void update_shouldRejectInvalidRequest() throws Exception {

        CategoryDto request = CategoryDto.builder()
                .name("")
                .userId(null)
                .build();

        mockMvc.perform(put("/api/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(categoryService, never())
                .update(anyLong(), any(CategoryDto.class));
    }


    @Test
    void update_shouldRejectInvalidId() throws Exception {

        CategoryDto request = CategoryDto.builder()
                .name("Food")
                .userId(1L)
                .build();

        mockMvc.perform(put("/api/categories/abc")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(categoryService, never())
                .update(anyLong(), any(CategoryDto.class));
    }


    // =========================
    // DELETE
    // =========================

    @Test
    void delete_shouldReturnNoContent() throws Exception {

        doNothing().when(categoryService)
                .delete(1L, 1L);

        mockMvc.perform(delete("/api/categories/1")
                        .param("userId", "1"))
                .andExpect(status().isNoContent());

        verify(categoryService).delete(1L, 1L);
    }


    @Test
    void delete_shouldRejectMissingUserId() throws Exception {

        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isBadRequest());

        verify(categoryService, never())
                .delete(anyLong(), anyLong());
    }


    @Test
    void delete_shouldRejectInvalidId() throws Exception {

        mockMvc.perform(delete("/api/categories/abc")
                        .param("userId", "1"))
                .andExpect(status().isBadRequest());

        verify(categoryService, never())
                .delete(anyLong(), anyLong());
    }
}