package com.taskflow.api.service;

import com.taskflow.api.dto.CategoryRequestDTO;
import com.taskflow.api.dto.CategoryResponseDTO;
import com.taskflow.api.exception.DuplicateResourceException;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.model.Category;
import com.taskflow.api.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(CategoryResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponseDTO getCategoryById(Long id) {
        Category category = findCategoryEntityById(id);
        return CategoryResponseDTO.fromEntity(category);
    }

    @Transactional
    public CategoryResponseDTO createCategory(CategoryRequestDTO requestDTO) {
        String normalizedName = validateAndNormalizeName(requestDTO != null ? requestDTO.name() : null);
        if (categoryRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new DuplicateResourceException("Ya existe una categoría con el nombre: " + normalizedName);
        }
        String normalizedDescription = normalizeDescription(requestDTO.description());
        Category category = new Category(normalizedName, normalizedDescription);
        Category savedCategory = categoryRepository.save(category);
        return CategoryResponseDTO.fromEntity(savedCategory);
    }

    @Transactional
    public CategoryResponseDTO updateCategory(Long id, CategoryRequestDTO requestDTO) {
        Category category = findCategoryEntityById(id);
        String normalizedName = validateAndNormalizeName(requestDTO != null ? requestDTO.name() : null);
        if (!category.getName().equalsIgnoreCase(normalizedName)
                && categoryRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new DuplicateResourceException("Ya existe una categoría con el nombre: " + normalizedName);
        }
        category.setName(normalizedName);
        category.setDescription(normalizeDescription(requestDTO.description()));
        Category updatedCategory = categoryRepository.save(category);
        return CategoryResponseDTO.fromEntity(updatedCategory);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = findCategoryEntityById(id);
        categoryRepository.delete(category);
    }

    private Category findCategoryEntityById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + id));
    }

    private String validateAndNormalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio");
        }
        return name.trim();
    }

    private String normalizeDescription(String description) {
        return description != null ? description.trim() : null;
    }
}
