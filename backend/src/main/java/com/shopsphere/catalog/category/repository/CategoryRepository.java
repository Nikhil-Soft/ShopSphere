package com.shopsphere.catalog.category.repository;

import com.shopsphere.catalog.category.entity.Category;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository
        extends JpaRepository<Category, Long> {

    List<Category> findByActiveTrueOrderByNameAsc();

    boolean existsByNameIgnoreCaseAndParentIsNull(String name);
}
