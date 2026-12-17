package com.shopsphere.order.controller;

import com.shopsphere.order.dto.CreateOrderRequest;
import com.shopsphere.order.dto.OrderResponse;
import com.shopsphere.order.service.OrderService;
import com.shopsphere.user.entity.User;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @AuthenticationPrincipal User user) {

        return orderService.createOrder(request, user);
    }

    @GetMapping
    public List<OrderResponse> getMyOrders(
            @AuthenticationPrincipal User user) {

        return orderService.getMyOrders(user);
    }

    @GetMapping("/{id}")
    public OrderResponse getMyOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {

        return orderService.getMyOrder(id, user);
    }

    // Customer: cancel their own order
    @PatchMapping("/{id}/cancel")
    public OrderResponse cancelOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {

        return orderService.cancelOrder(id, user);
    }
}
