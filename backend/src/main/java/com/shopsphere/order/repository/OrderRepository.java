
package com.shopsphere.order.repository;

import com.shopsphere.order.entity.Order;
import com.shopsphere.order.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;


public interface OrderRepository extends JpaRepository<Order, Long> {

    // Customer: get their own orders
    List<Order> findByUser_IdOrderByCreatedAtDesc(Long userId);

    // Customer: get one of their own orders
    Optional<Order> findByIdAndUser_Id(Long orderId, Long userId);

    long countByStatus(
            com.shopsphere.order.entity.OrderStatus status
    );

    @Query("""
    SELECT COALESCE(SUM(o.totalAmount), 0)
    FROM Order o
    WHERE o.status <> :status
    """)
    BigDecimal calculateTotalOrderValueExcludingStatus(
            @Param("status") OrderStatus status
    );

    // Admin: get all orders
    List<Order> findAllByOrderByCreatedAtDesc();

    List<Order> findTop5ByOrderByCreatedAtDesc();
}
