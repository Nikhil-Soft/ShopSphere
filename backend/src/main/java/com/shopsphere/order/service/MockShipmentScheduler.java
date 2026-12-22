package com.shopsphere.order.service;

import com.shopsphere.order.dto.OrderResponse;
import com.shopsphere.order.entity.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MockShipmentScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(MockShipmentScheduler.class);

    private final OrderService orderService;
    private final CourierTrackingService courierTrackingService;

    public MockShipmentScheduler(
            OrderService orderService,
            CourierTrackingService courierTrackingService) {

        this.orderService = orderService;
        this.courierTrackingService = courierTrackingService;
    }

    @Scheduled(
            fixedDelayString =
                    "${shopsphere.mock-tracking.interval-ms:300000}"
    )
    public void updateShipmentStatuses() {

        log.info("Starting mock shipment tracking cycle");

        List<OrderResponse> orders = orderService.getAllOrders();

        for (OrderResponse order : orders) {

            OrderStatus status = order.status();

            if (!isEligibleForTracking(status)) {
                continue;
            }

            try {

                courierTrackingService.simulateNextUpdate(
                        order.orderId()
                );

                log.info(
                        "Mock shipment updated for order ID: {}",
                        order.orderId()
                );

            } catch (Exception exception) {

                log.error(
                        "Failed to update shipment for order ID: {}",
                        order.orderId(),
                        exception
                );
            }
        }

        log.info("Mock shipment tracking cycle completed");
    }

    private boolean isEligibleForTracking(OrderStatus status) {

        return status == OrderStatus.PENDING
                || status == OrderStatus.CONFIRMED
                || status == OrderStatus.PROCESSING
                || status == OrderStatus.SHIPPED
                || status == OrderStatus.OUT_FOR_DELIVERY;
    }
}