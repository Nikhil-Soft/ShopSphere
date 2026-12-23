//package com.shopsphere.catalog.product.service;
//
//import com.shopsphere.catalog.category.entity.Category;
//import com.shopsphere.catalog.category.repository.CategoryRepository;
//
//import com.shopsphere.catalog.product.dto.*;
//import com.shopsphere.catalog.product.entity.Product;
//import com.shopsphere.catalog.product.repository.ProductRepository;
//
//import org.springframework.data.domain.*;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//@Service
//public class ProductService {
//
//    private final ProductRepository productRepository;
//    private final CategoryRepository categoryRepository;
//
//    public ProductService(
//            ProductRepository productRepository,
//            CategoryRepository categoryRepository) {
//
//        this.productRepository = productRepository;
//        this.categoryRepository = categoryRepository;
//    }
//
//    @Transactional
//    public ProductResponse create(ProductRequest request) {
//
//        String sku = request.sku().trim();
//
//        if (productRepository.existsBySkuIgnoreCase(sku)) {
//            throw new IllegalArgumentException(
//                    "Product SKU already exists"
//            );
//        }
//
//        Product product = new Product();
//
//        mapRequest(product, request);
//
//        return mapResponse(productRepository.save(product));
//    }
//
//    @Transactional
//    public ProductResponse update(
//            Long id,
//            ProductRequest request) {
//
//        Product product = productRepository.findById(id)
//                .orElseThrow(() ->
//                        new IllegalArgumentException(
//                                "Product not found: " + id
//                        )
//                );
//
//        String sku = request.sku().trim();
//
//        if (!product.getSku().equalsIgnoreCase(sku)
//                && productRepository.existsBySkuIgnoreCase(sku)) {
//
//            throw new IllegalArgumentException(
//                    "Product SKU already exists"
//            );
//        }
//
//        mapRequest(product, request);
//
//        return mapResponse(productRepository.save(product));
//    }
//
//    @Transactional(readOnly = true)
//    public Page<ProductResponse> getAll(
//            String keyword,
//            Long categoryId,
//            int page,
//            int size,
//            String sortBy,
//            String direction) {
//
//        if (page < 0 || size < 1 || size > 100) {
//            throw new IllegalArgumentException(
//                    "Invalid pagination parameters"
//            );
//        }
//
//        if (!"name".equals(sortBy)
//                && !"price".equals(sortBy)
//                && !"createdAt".equals(sortBy)) {
//
//            throw new IllegalArgumentException(
//                    "Unsupported sort field"
//            );
//        }
//
//        Sort.Direction sortDirection =
//                "desc".equalsIgnoreCase(direction)
//                        ? Sort.Direction.DESC
//                        : Sort.Direction.ASC;
//
//        Pageable pageable = PageRequest.of(
//                page,
//                size,
//                Sort.by(sortDirection, sortBy)
//        );
//
//        String searchKeyword =
//                keyword == null || keyword.isBlank()
//                        ? null
//                        : keyword.trim();
//
//        Page<Product> products;
//
//        if (searchKeyword != null && categoryId != null) {
//
//            products = productRepository.searchByKeywordAndCategory(
//                    searchKeyword,
//                    categoryId,
//                    pageable
//            );
//
//        } else if (searchKeyword != null) {
//
//            products = productRepository.searchByKeyword(
//                    searchKeyword,
//                    pageable
//            );
//
//        } else if (categoryId != null) {
//
//            products = productRepository.findByActiveTrueAndCategory_Id(
//                    categoryId,
//                    pageable
//            );
//
//        } else {
//
//            products = productRepository.findByActiveTrue(pageable);
//        }
//
//        return products.map(this::mapResponse);
//    }
//
//    @Transactional(readOnly = true)
//    public ProductResponse getById(Long id) {
//
//        Product product = productRepository
//                .findByIdAndActiveTrue(id)
//                .orElseThrow(() ->
//                        new IllegalArgumentException(
//                                "Product not found: " + id
//                        )
//                );
//
//        return mapResponse(product);
//    }
//
//    @Transactional
//    public void delete(Long id) {
//
//        Product product = productRepository.findById(id)
//                .orElseThrow(() ->
//                        new IllegalArgumentException(
//                                "Product not found: " + id
//                        )
//                );
//
//        // Soft delete
//        product.setActive(false);
//
//        productRepository.save(product);
//    }
//
//    private void mapRequest(
//            Product product,
//            ProductRequest request) {
//
//        Category category = categoryRepository
//                .findById(request.categoryId())
//                .orElseThrow(() ->
//                        new IllegalArgumentException(
//                                "Category not found"
//                        )
//                );
//
//        if (Boolean.FALSE.equals(category.getActive())) {
//            throw new IllegalArgumentException(
//                    "Cannot assign an inactive category"
//            );
//        }
//
//        if (request.stockQuantity() == null
//                || request.stockQuantity() < 0) {
//
//            throw new IllegalArgumentException(
//                    "Stock quantity cannot be negative"
//            );
//        }
//
//        product.setName(request.name().trim());
//        product.setDescription(request.description());
//        product.setSku(request.sku().trim());
//        product.setPrice(request.price());
//        product.setCategory(category);
//        product.setBrand(request.brand());
//        product.setImageUrl(request.imageUrl());
//        product.setStockQuantity(request.stockQuantity());
//        product.setActive(true);
//    }
//
//    private ProductResponse mapResponse(Product product) {
//
//        return new ProductResponse(
//                product.getId(),
//                product.getName(),
//                product.getDescription(),
//                product.getSku(),
//                product.getPrice(),
//                product.getCategory() != null
//                        ? product.getCategory().getId() : null,
//                product.getCategory() != null
//                        ? product.getCategory().getName() : null,
//                product.getBrand(),
//                product.getImageUrl(),
//                product.getActive(),
//                product.getCreatedAt(),
//                product.getStockQuantity()
//        );
//    }
//}


package com.shopsphere.catalog.product.service;

import com.shopsphere.catalog.category.entity.Category;
import com.shopsphere.catalog.category.repository.CategoryRepository;
import com.shopsphere.catalog.product.dto.*;
import com.shopsphere.catalog.product.entity.Product;
import com.shopsphere.catalog.product.repository.ProductRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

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
        String sku = request.sku().trim();

        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new IllegalArgumentException("Product SKU already exists");
        }

        Product product = new Product();
        mapRequest(product, request);

        return mapResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found: " + id));

        String sku = request.sku().trim();

        if (!product.getSku().equalsIgnoreCase(sku)
                && productRepository.existsBySkuIgnoreCase(sku)) {
            throw new IllegalArgumentException("Product SKU already exists");
        }

        mapRequest(product, request);

        return mapResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getAll(
            String keyword,
            Long categoryId,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            boolean inStockOnly,
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid pagination parameters");
        }

        if (!"name".equals(sortBy)
                && !"price".equals(sortBy)
                && !"createdAt".equals(sortBy)) {
            throw new IllegalArgumentException("Unsupported sort field");
        }

        if (minPrice != null && minPrice.signum() < 0) {
            throw new IllegalArgumentException("Minimum price cannot be negative");
        }

        if (maxPrice != null && maxPrice.signum() < 0) {
            throw new IllegalArgumentException("Maximum price cannot be negative");
        }

        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(
                    "Minimum price cannot exceed maximum price");
        }

        Sort.Direction sortDirection =
                "desc".equalsIgnoreCase(direction)
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        String searchKeyword =
                keyword == null || keyword.isBlank()
                        ? null
                        : keyword.trim();

        String searchBrand =
                brand == null || brand.isBlank()
                        ? null
                        : brand.trim();

        return productRepository.searchActiveProducts(
                searchKeyword,
                categoryId,
                searchBrand,
                minPrice,
                maxPrice,
                inStockOnly,
                pageable
        ).map(this::mapResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        Product product = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found: " + id));

        return mapResponse(product);
    }

    @Transactional
    public void delete(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found: " + id));

        product.setActive(false);
        productRepository.save(product);
    }

    private void mapRequest(Product product, ProductRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));

        if (Boolean.FALSE.equals(category.getActive())) {
            throw new IllegalArgumentException(
                    "Cannot assign an inactive category");
        }

        if (request.stockQuantity() == null || request.stockQuantity() < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative");
        }

        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setSku(request.sku().trim());
        product.setPrice(request.price());
        product.setCategory(category);
        product.setBrand(request.brand());
        product.setImageUrl(request.imageUrl());
        product.setStockQuantity(request.stockQuantity());
        product.setActive(true);
    }

    private ProductResponse mapResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getPrice(),
                product.getCategory() != null
                        ? product.getCategory().getId()
                        : null,
                product.getCategory() != null
                        ? product.getCategory().getName()
                        : null,
                product.getBrand(),
                product.getImageUrl(),
                product.getActive(),
                product.getCreatedAt(),
                product.getStockQuantity()
        );
    }
}
