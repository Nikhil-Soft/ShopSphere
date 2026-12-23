//package com.shopsphere.catalog.product.repository;
//
//import com.shopsphere.catalog.product.entity.Product;
//import jakarta.persistence.LockModeType;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Lock;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//
//import java.util.Optional;
//
//public interface ProductRepository extends JpaRepository<Product, Long> {
//
//    boolean existsBySkuIgnoreCase(String sku);
//
//    Optional<Product> findByIdAndActiveTrue(Long id);
//
//    // Lock an active product while processing an order.
//    @Lock(LockModeType.PESSIMISTIC_WRITE)
//    @Query("""
//        SELECT p
//        FROM Product p
//        WHERE p.id = :id
//        AND p.active = true
//        """)
//    Optional<Product> findActiveByIdForUpdate(@Param("id") Long id);
//
//    // Lock a product while restoring inventory during cancellation.
//    // This also works for inactive products.
//    @Lock(LockModeType.PESSIMISTIC_WRITE)
//    @Query("""
//        SELECT p
//        FROM Product p
//        WHERE p.id = :id
//        """)
//    Optional<Product> findByIdForUpdate(@Param("id") Long id);
//
//    // Get all active products
//    Page<Product> findByActiveTrue(Pageable pageable);
//
//    long countByActiveTrue();
//
//    // Get active products by category
//    Page<Product> findByActiveTrueAndCategory_Id(
//            Long categoryId,
//            Pageable pageable
//    );
//
//    // Search active products by keyword
//    @Query("""
//        SELECT p
//        FROM Product p
//        WHERE p.active = true
//        AND (
//            LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
//            OR LOWER(COALESCE(p.brand, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
//        )
//        """)
//    Page<Product> searchByKeyword(
//            @Param("keyword") String keyword,
//            Pageable pageable
//    );
//
//    // Search active products by keyword and category
//    @Query("""
//        SELECT p
//        FROM Product p
//        WHERE p.active = true
//        AND (
//            LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
//            OR LOWER(COALESCE(p.brand, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
//        )
//        AND p.category.id = :categoryId
//        """)
//    Page<Product> searchByKeywordAndCategory(
//            @Param("keyword") String keyword,
//            @Param("categoryId") Long categoryId,
//            Pageable pageable
//    );
//
//    Optional<Product> findBySkuIgnoreCase(String sku);
//}



package com.shopsphere.catalog.product.repository;

import com.shopsphere.catalog.product.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository
        extends JpaRepository<Product, Long>, ProductSearchRepository {

    boolean existsBySkuIgnoreCase(String sku);

    Optional<Product> findByIdAndActiveTrue(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT p
        FROM Product p
        WHERE p.id = :id
          AND p.active = true
        """)
    Optional<Product> findActiveByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT p
        FROM Product p
        WHERE p.id = :id
        """)
    Optional<Product> findByIdForUpdate(@Param("id") Long id);

    Page<Product> findByActiveTrue(
            org.springframework.data.domain.Pageable pageable
    );

    Page<Product> findByActiveTrueAndCategory_Id(
            Long categoryId,
            org.springframework.data.domain.Pageable pageable
    );

    long countByActiveTrue();

    Optional<Product> findBySkuIgnoreCase(String sku);
}
