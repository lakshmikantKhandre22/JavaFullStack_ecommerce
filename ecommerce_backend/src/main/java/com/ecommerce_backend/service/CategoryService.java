package com.ecommerce_backend.service;

import com.ecommerce_backend.dto.CategoryRequest;
import com.ecommerce_backend.dto.CategoryResponse;
import com.ecommerce_backend.entity.Category;
import com.ecommerce_backend.exception.DuplicateResourceException;
import com.ecommerce_backend.exception.ResourceNotFoundException;
import com.ecommerce_backend.repository.CategoryRepository;
import com.ecommerce_backend.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository,
                           ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        checkDuplicate(null, request.name(), request.slug());

        Category category = new Category(request.name().trim(), request.slug().trim());
        category.update(category.getName(), category.getSlug(), request.active());
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findById(id);
        checkDuplicate(id, request.name(), request.slug());
        category.update(request.name().trim(), request.slug().trim(), request.active());
        return toResponse(categoryRepository.save(category));
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return categoryRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        Category category = findById(id);

        if (productRepository.existsByCategoryIdAndActiveTrue(id)) {
            throw new DuplicateResourceException("Category cannot be deleted while active products use it.");
        }

        category.deactivate();
        categoryRepository.save(category);
    }

    private Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    private void checkDuplicate(Long currentId, String name, String slug) {
        categoryRepository.findByNameIgnoreCase(name.trim()).ifPresent(category -> {
            if (!category.getId().equals(currentId)) {
                throw new DuplicateResourceException("Category name already exists.");
            }
        });

        categoryRepository.findBySlugIgnoreCase(slug.trim()).ifPresent(category -> {
            if (!category.getId().equals(currentId)) {
                throw new DuplicateResourceException("Category slug already exists.");
            }
        });
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(),
                category.getSlug(), category.isActive());
    }
}
