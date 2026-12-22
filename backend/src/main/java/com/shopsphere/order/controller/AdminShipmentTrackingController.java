package com.shopsphere.order.controller;

import com.shopsphere.order.dto.OrderResponse;
import com.shopsphere.order.service.CourierTrackingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/orders")
public class AdminShipmentTrackingController {

    private final CourierTrackingService courierTrackingService;

    public AdminShipmentTrackingController(
            CourierTrackingService courierTrackingService) {
        this.courierTrackingService = courierTrackingService;
    }

    @PostMapping("/{orderId}/shipment/simulate-next")
    public ResponseEntity<OrderResponse> simulateNextUpdate(
            @PathVariable Long orderId) {

        OrderResponse response =
                courierTrackingService.simulateNextUpdate(orderId);

        return ResponseEntity.ok(response);
    }
}