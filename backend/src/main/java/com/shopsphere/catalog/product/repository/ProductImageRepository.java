
package com.shopsphere.catalog.product.repository;

import com.shopsphere.catalog.product.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductImageRepository
        extends JpaRepository<ProductImage, Long> {

    List<ProductImage> findByProduct_IdOrderByDisplayOrderAscIdAsc(
            Long productId
    );

    Optional<ProductImage> findByIdAndProduct_Id(
            Long imageId,
            Long productId
    );

    long countByProduct_Id(Long productId);
}
