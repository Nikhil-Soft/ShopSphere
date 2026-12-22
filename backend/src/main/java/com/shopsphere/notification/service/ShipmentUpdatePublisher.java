
package com.shopsphere.notification.service;

import com.shopsphere.order.entity.Order;
import com.shopsphere.order.entity.OrderStatus;
import com.shopsphere.notification.dto.ShipmentUpdateMessage;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;

@Service
public class ShipmentUpdatePublisher {

    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationService notificationService;

    public ShipmentUpdatePublisher(
            SimpMessagingTemplate messagingTemplate,
            NotificationService notificationService) {

        this.messagingTemplate = messagingTemplate;
        this.notificationService = notificationService;
    }

    public void publish(
            Order order,
            OrderStatus status,
            String description,
            LocalDateTime createdAt) {

        ShipmentUpdateMessage message =
                new ShipmentUpdateMessage(
                        order.getId(),
                        status,
                        description,
                        createdAt
                );

        String customerEmail = order.getUser().getEmail();

        // 1. Persist notification in the current transaction.
        notificationService.createShipmentNotification(
                order.getUser(),
                order.getId(),
                "Order shipment update",
                description
        );

        // 2. Publish only after the transaction commits.
        Runnable publishUpdate = () ->
                messagingTemplate.convertAndSendToUser(
                        customerEmail,
                        "/queue/shipment-updates",
                        message
                );

        if (TransactionSynchronizationManager.isSynchronizationActive()) {

            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {

                        @Override
                        public void afterCommit() {
                            publishUpdate.run();
                        }
                    }
            );

        } else {
            publishUpdate.run();
        }
    }
}
