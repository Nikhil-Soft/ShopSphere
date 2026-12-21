package com.shopsphere.order.repository;

import com.shopsphere.order.entity.ShipmentHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShipmentHistoryRepository
        extends JpaRepository<ShipmentHistory, Long> {

    List<ShipmentHistory> findByOrder_IdOrderByCreatedAtAsc(Long orderId);
}