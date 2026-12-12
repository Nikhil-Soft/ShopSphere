package com.shopsphere.admin.customer.controller;

import com.shopsphere.order.dto.OrderResponse;
import com.shopsphere.order.service.OrderService;
import com.shopsphere.user.repository.UserRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/customers")
public class AdminCustomerOrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    public AdminCustomerOrderController(
            OrderService orderService,
            UserRepository userRepository) {
        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    @GetMapping("/{customerId}/orders")
    public List<OrderResponse> getCustomerOrders(
            @PathVariable Long customerId) {

        userRepository.findCustomerById(customerId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found: " + customerId
                        )
                );

        return orderService.getOrdersForCustomer(customerId);
    }
}
