package com.nearmart.nearmart.service;

import com.nearmart.nearmart.dto.CategoryDto;
import com.nearmart.nearmart.model.Category;
import com.nearmart.nearmart.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import com.nearmart.nearmart.exception.DuplicateResourceException;
import com.nearmart.nearmart.exception.ResourceInUseException;
import com.nearmart.nearmart.exception.ResourceNotFoundException;
import com.nearmart.nearmart.repository.ListingRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryService {
    // new imports


// new field, next to categoryRepository
private final ListingRepository listingRepository;

@Transactional
public CategoryDto updateCategory(Long id, CategoryDto dto) {
    Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

    categoryRepository.findByName(dto.getName())
            .filter(existing -> !existing.getId().equals(id))
            .ifPresent(existing -> {
                throw new DuplicateResourceException("Category already exists: " + dto.getName());
            });

    category.setName(dto.getName());
    return toDto(categoryRepository.save(category));
}

@Transactional
public void deleteCategory(Long id) {
    if (!categoryRepository.existsById(id)) {
        throw new ResourceNotFoundException("Category not found with id: " + id);
    }
    if (listingRepository.existsByCategoryId(id)) {
        throw new ResourceInUseException("Cannot delete category: listings still use it");
    }
    categoryRepository.deleteById(id);
}

    private final CategoryRepository categoryRepository;

    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public CategoryDto createCategory(CategoryDto dto) {
        Category category = new Category();
        category.setName(dto.getName());
        Category saved = categoryRepository.save(category);
        return toDto(saved);
    }

    private CategoryDto toDto(Category category) {
        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setName(category.getName());
        return dto;
    }
}