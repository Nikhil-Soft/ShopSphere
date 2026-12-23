package com.shopsphere.catalog.product.repository;

import com.shopsphere.catalog.product.entity.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Repository
public class ProductSearchRepositoryImpl implements ProductSearchRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Product> searchActiveProducts(
            String keyword,
            Long categoryId,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            boolean inStockOnly,
            Pageable pageable) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        // Main product query
        CriteriaQuery<Product> query = cb.createQuery(Product.class);
        Root<Product> root = query.from(Product.class);

        List<Predicate> predicates = buildPredicates(
                cb, root, keyword, categoryId,
                brand, minPrice, maxPrice, inStockOnly
        );

        query.select(root)
                .where(predicates.toArray(new Predicate[0]));

        // Apply sorting
        if (pageable.getSort().isSorted()) {
            List<jakarta.persistence.criteria.Order> orders =
                    new ArrayList<>();

            pageable.getSort().forEach(sort -> {
                if (sort.isAscending()) {
                    orders.add(cb.asc(root.get(sort.getProperty())));
                } else {
                    orders.add(cb.desc(root.get(sort.getProperty())));
                }
            });

            query.orderBy(orders);
        }

        TypedQuery<Product> typedQuery =
                entityManager.createQuery(query);

        typedQuery.setFirstResult(
                Math.toIntExact(pageable.getOffset())
        );
        typedQuery.setMaxResults(pageable.getPageSize());

        List<Product> products = typedQuery.getResultList();

        // Count query for pagination
        CriteriaQuery<Long> countQuery =
                cb.createQuery(Long.class);

        Root<Product> countRoot =
                countQuery.from(Product.class);

        List<Predicate> countPredicates = buildPredicates(
                cb, countRoot, keyword, categoryId,
                brand, minPrice, maxPrice, inStockOnly
        );

        countQuery.select(cb.count(countRoot))
                .where(countPredicates.toArray(new Predicate[0]));

        Long total = entityManager.createQuery(countQuery)
                .getSingleResult();

        return new PageImpl<>(products, pageable, total);
    }

    private List<Predicate> buildPredicates(
            CriteriaBuilder cb,
            Root<Product> root,
            String keyword,
            Long categoryId,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            boolean inStockOnly) {

        List<Predicate> predicates = new ArrayList<>();

        predicates.add(cb.isTrue(root.get("active")));

        if (keyword != null && !keyword.isBlank()) {
            String search = "%" +
                    keyword.trim().toLowerCase(Locale.ROOT) + "%";

            Predicate nameMatch = cb.like(
                    cb.lower(root.get("name")),
                    search
            );

            Predicate brandMatch = cb.like(
                    cb.lower(
                            cb.coalesce(root.get("brand"), "")
                    ),
                    search
            );

            predicates.add(cb.or(nameMatch, brandMatch));
        }

        if (categoryId != null) {
            predicates.add(
                    cb.equal(
                            root.get("category").get("id"),
                            categoryId
                    )
            );
        }

        if (brand != null && !brand.isBlank()) {
            predicates.add(
                    cb.equal(
                            cb.lower(
                                    cb.coalesce(root.get("brand"), "")
                            ),
                            brand.trim().toLowerCase(Locale.ROOT)
                    )
            );
        }

        if (minPrice != null) {
            predicates.add(
                    cb.greaterThanOrEqualTo(
                            root.get("price"), minPrice
                    )
            );
        }

        if (maxPrice != null) {
            predicates.add(
                    cb.lessThanOrEqualTo(
                            root.get("price"), maxPrice
                    )
            );
        }

        if (inStockOnly) {
            predicates.add(
                    cb.greaterThan(root.get("stockQuantity"), 0)
            );
        }

        return predicates;
    }
}