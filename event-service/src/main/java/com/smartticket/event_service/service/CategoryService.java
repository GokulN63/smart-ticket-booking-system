package com.smartticket.event_service.service;

import com.smartticket.event_service.dto.request.CategoryRequest;
import com.smartticket.event_service.dto.response.CategoryResponse;
import com.smartticket.event_service.entity.Category;
import com.smartticket.event_service.exception.BusinessException;
import com.smartticket.event_service.repository.CategoryRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public CategoryResponse create(CategoryRequest request) {

        String name = request.name().trim();

        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessException(
                "Category already exists"
            );
        }

        Category category = Category.builder()
            .name(name)
            .description(request.description())
            .build();

        return toResponse(categoryRepository.save(category));
    }

    public List<CategoryResponse> getAll() {

        return categoryRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private CategoryResponse toResponse(Category category) {

        return new CategoryResponse(
            category.getId(),
            category.getName(),
            category.getDescription()
        );
    }
}