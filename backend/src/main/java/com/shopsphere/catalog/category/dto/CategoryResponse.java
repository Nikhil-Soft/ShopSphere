package com.shopsphere.catalog.category.dto;

public record CategoryResponse(

        Long id,
        String name,
        String description,
        Long parentId,
        String parentName,
        Boolean active

) {}
