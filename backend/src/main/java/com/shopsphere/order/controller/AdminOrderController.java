package com.shopsphere.order.controller;

import com.shopsphere.order.dto.OrderResponse;
import com.shopsphere.order.dto.UpdateOrderStatusRequest;
import com.shopsphere.order.dto.UpdateShipmentRequest;
import com.shopsphere.order.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Get all customer orders
    @GetMapping
    public List<OrderResponse> getAllOrders() {
        return orderService.getAllOrders();
    }

    // Get order details
    @GetMapping("/{id}")
    public OrderResponse getOrderById(@PathVariable Long id) {
        return orderService.getOrderForAdmin(id);
    }

    // Update order status
    @PatchMapping("/{id}/status")
    public OrderResponse updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {

        return orderService.updateOrderStatus(
                id,
                request.status()
        );
    }

    // Update shipment and tracking information
    @PatchMapping("/{id}/shipment")
    public OrderResponse updateShipment(
            @PathVariable Long id,
            @Valid @RequestBody UpdateShipmentRequest request) {

        return orderService.updateShipment(id, request);
    }

    // Mark COD payment as paid
    @PatchMapping("/{id}/payment")
    public OrderResponse markPaymentAsPaid(@PathVariable Long id) {
        return orderService.markCodPaymentAsPaid(id);
    }
}
