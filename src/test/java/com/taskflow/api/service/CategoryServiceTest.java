package com.taskflow.api.service;

import com.taskflow.api.dto.CategoryRequestDTO;
import com.taskflow.api.dto.CategoryResponseDTO;
import com.taskflow.api.exception.DuplicateResourceException;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.model.Category;
import com.taskflow.api.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void createCategoryRejectsDuplicateIgnoreCase() {
        when(categoryRepository.existsByNameIgnoreCase("Trabajo")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.createCategory(new CategoryRequestDTO("  Trabajo  ", "Desc")))
                .isInstanceOf(DuplicateResourceException.class);

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void createCategorySavesWhenUnique() {
        when(categoryRepository.existsByNameIgnoreCase("Hogar")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> {
            Category saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        CategoryResponseDTO created = categoryService.createCategory(
                new CategoryRequestDTO("  Hogar  ", "  Tareas domésticas  ")
        );

        assertThat(created.id()).isEqualTo(10L);
        assertThat(created.name()).isEqualTo("Hogar");
        assertThat(created.description()).isEqualTo("Tareas domésticas");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void updateCategoryAllowsSameNameWithDifferentCase() {
        Category existing = new Category(1L, "Trabajo", "Old");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponseDTO updated = categoryService.updateCategory(1L, new CategoryRequestDTO("trabajo", "Updated"));

        assertThat(updated.name()).isEqualTo("trabajo");
        assertThat(updated.description()).isEqualTo("Updated");
        verify(categoryRepository, never()).existsByNameIgnoreCase(any());
    }

    @Test
    void updateCategoryRejectsCollisionWithAnotherCategory() {
        Category existing = new Category(1L, "Trabajo", "Old");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.existsByNameIgnoreCase("Estudio")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.updateCategory(1L, new CategoryRequestDTO("Estudio", "Desc")))
                .isInstanceOf(DuplicateResourceException.class);

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void getCategoryByIdThrowsNotFoundWhenMissing() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.getCategoryById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
