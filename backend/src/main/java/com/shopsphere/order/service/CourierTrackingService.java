package com.shopsphere.order.service;

import com.shopsphere.order.dto.OrderResponse;
import com.shopsphere.order.entity.OrderStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourierTrackingService {

    private final OrderService orderService;

    public CourierTrackingService(OrderService orderService) {
        this.orderService = orderService;
    }

    @Transactional
    public OrderResponse simulateNextUpdate(Long orderId) {

        OrderResponse order = orderService.getOrderForAdmin(orderId);

        OrderStatus nextStatus = getNextStatus(order.status());

        return orderService.updateOrderStatus(orderId, nextStatus);
    }

    private OrderStatus getNextStatus(OrderStatus currentStatus) {

        return switch (currentStatus) {

            case PENDING -> OrderStatus.CONFIRMED;

            case CONFIRMED -> OrderStatus.PROCESSING;

            case PROCESSING -> OrderStatus.SHIPPED;

            case SHIPPED -> OrderStatus.OUT_FOR_DELIVERY;

            case OUT_FOR_DELIVERY -> OrderStatus.DELIVERED;

            case DELIVERED ->
                    throw new IllegalStateException(
                            "Order has already been delivered."
                    );

            case CANCELLED ->
                    throw new IllegalStateException(
                            "Cannot update a cancelled order."
                    );
        };
    }
}