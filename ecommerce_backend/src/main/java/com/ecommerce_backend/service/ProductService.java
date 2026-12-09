package com.ecommerce_backend.service;

import com.ecommerce_backend.dto.CategoryResponse;
import com.ecommerce_backend.dto.ProductRequest;
import com.ecommerce_backend.dto.ProductResponse;
import com.ecommerce_backend.entity.Category;
import com.ecommerce_backend.entity.Product;
import com.ecommerce_backend.exception.DuplicateResourceException;
import com.ecommerce_backend.exception.ResourceNotFoundException;
import com.ecommerce_backend.repository.CategoryRepository;
import com.ecommerce_backend.repository.ProductRepository;
import com.ecommerce_backend.specification.ProductSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        checkDuplicate(request.slug(), null);
        Category category = findCategory(request.categoryId());

        Product product = new Product(
                request.name().trim(),
                request.slug().trim(),
                request.description(),
                request.imageUrl(),
                request.price(),
                request.stockQuantity(),
                category
        );
        product.update(product.getName(), product.getSlug(), product.getDescription(),
                product.getImageUrl(), product.getPrice(), product.getStockQuantity(), request.active(), category);

        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findById(id);
        checkDuplicate(request.slug(), id);
        Category category = findCategory(request.categoryId());

        product.update(request.name().trim(), request.slug().trim(), request.description(),
                request.imageUrl(), request.price(), request.stockQuantity(), request.active(), category);
        return toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return toResponse(findById(id));
    }


    @Transactional(readOnly = true)
    public Page<ProductResponse> search(String search, Long categoryId,
                                        BigDecimal minPrice, BigDecimal maxPrice,
                                        String sort, int page, int size) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("Minimum price cannot be greater than maximum price.");
        }

        Sort sortOption = switch (sort == null ? "newest" : sort) {
            case "priceAsc" -> Sort.by("price").ascending();
            case "priceDesc" -> Sort.by("price").descending();
            default -> Sort.by("createdAt").descending();
        };

        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), sortOption);
        Page<Product> products = productRepository.findAll(
                ProductSpecification.filter(search, categoryId, minPrice, maxPrice), pageable);

        return products.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAll() {
        return productRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        Product product = findById(id);
        product.deactivate();
        productRepository.save(product);
    }

    private Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    private Category findCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
    }

    private void checkDuplicate(String slug, Long currentId) {
        productRepository.findBySlugIgnoreCase(slug.trim()).ifPresent(product -> {
            if (!product.getId().equals(currentId)) {
                throw new DuplicateResourceException("Product slug already exists.");
            }
        });
    }

    private ProductResponse toResponse(Product product) {
        Category category = product.getCategory();
        CategoryResponse categoryResponse = new CategoryResponse(
                category.getId(), category.getName(), category.getSlug(), category.isActive());

        return new ProductResponse(
                product.getId(), product.getName(), product.getSlug(),
                product.getDescription(), product.getImageUrl(), product.getPrice(), product.getStockQuantity(),
                product.isActive(), categoryResponse
        );
    }
}

