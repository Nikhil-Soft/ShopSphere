package com.shopsphere.admin.dashboard.service;

import com.shopsphere.admin.dashboard.dto.DashboardStatsResponse;
import com.shopsphere.catalog.product.repository.ProductRepository;
import com.shopsphere.order.entity.OrderStatus;
import com.shopsphere.order.repository.OrderRepository;
import com.shopsphere.order.service.OrderService;
import com.shopsphere.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderService orderService;

    public DashboardService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            OrderService orderService) {

        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderService = orderService;
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse getDashboardStats() {

        return new DashboardStatsResponse(
                orderRepository.count(),
                productRepository.countByActiveTrue(),
                userRepository.countCustomers(),
                orderRepository.calculateTotalOrderValueExcludingStatus(
                        OrderStatus.CANCELLED
                ),
                orderRepository.countByStatus(OrderStatus.PENDING),
                orderRepository.countByStatus(OrderStatus.CONFIRMED),
                orderRepository.countByStatus(OrderStatus.PROCESSING),
                orderRepository.countByStatus(OrderStatus.SHIPPED),
                orderRepository.countByStatus(OrderStatus.DELIVERED),
                orderRepository.countByStatus(OrderStatus.CANCELLED),
                orderService.getRecentOrders()
        );
    }
}
