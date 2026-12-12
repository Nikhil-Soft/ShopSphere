package com.shopsphere.catalog.category.service;

import com.shopsphere.catalog.category.dto.*;
        import com.shopsphere.catalog.category.entity.Category;
import com.shopsphere.catalog.category.repository.CategoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {

        Category category = new Category();

        mapRequest(category, request);

        return mapResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(
            Long id,
            CategoryRequest request) {

        Category category = getCategory(id);

        mapRequest(category, request);

        return mapResponse(categoryRepository.save(category));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {

        return categoryRepository
                .findByActiveTrueOrderByNameAsc()
                .stream()
                .map(this::mapResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {

        return mapResponse(getCategory(id));
    }

    @Transactional
    public void delete(Long id) {

        Category category = getCategory(id);

        if (categoryRepository.existsById(id)) {
            category.setActive(false);
            categoryRepository.save(category);
        }
    }

    private Category getCategory(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Category not found: " + id
                        )
                );
    }

    private void mapRequest(
            Category category,
            CategoryRequest request) {

        category.setName(request.name().trim());
        category.setDescription(request.description());

        if (request.parentId() != null) {

            if (category.getId() != null &&
                    category.getId().equals(request.parentId())) {
                throw new IllegalArgumentException(
                        "Category cannot be its own parent"
                );
            }

            Category parent = getCategory(request.parentId());

            if (Boolean.FALSE.equals(parent.getActive())) {
                throw new IllegalArgumentException(
                        "Parent category is inactive"
                );
            }

            category.setParent(parent);

        } else {
            category.setParent(null);
        }
    }

    private CategoryResponse mapResponse(Category category) {

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getParent() != null
                        ? category.getParent().getId() : null,
                category.getParent() != null
                        ? category.getParent().getName() : null,
                category.getActive()
        );
    }
}
