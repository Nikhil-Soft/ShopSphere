//package com.shopsphere.order.service;
//
//import com.shopsphere.notification.entity.Notification;
//import com.shopsphere.notification.repository.NotificationRepository;
//import com.shopsphere.order.dto.ShipmentUpdateMessage;
//import com.shopsphere.order.entity.Order;
//import com.shopsphere.order.entity.OrderStatus;
//
//import org.springframework.messaging.simp.SimpMessagingTemplate;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDateTime;
//
//@Service
//public class ShipmentUpdatePublisher {
//
//    private final SimpMessagingTemplate messagingTemplate;
//    private final NotificationRepository notificationRepository;
//
//    public ShipmentUpdatePublisher(
//            SimpMessagingTemplate messagingTemplate,
//            NotificationRepository notificationRepository) {
//
//        this.messagingTemplate = messagingTemplate;
//        this.notificationRepository = notificationRepository;
//    }
//
//    @Transactional
//    public void publish(
//            Order order,
//            OrderStatus status,
//            String description,
//            LocalDateTime createdAt) {
//
//        // 1. Create persistent notification
//        Notification notification = new Notification();
//
//        notification.setUser(order.getUser());
//        notification.setOrderId(order.getId());
//        notification.setTitle("Order Shipment Update");
//        notification.setMessage(description);
//        notification.setNotificationType("SHIPMENT");
//        notification.setRead(false);
//
//        notificationRepository.save(notification);
//
//        // 2. Prepare WebSocket message
//        ShipmentUpdateMessage message =
//                new ShipmentUpdateMessage(
//                        order.getId(),
//                        status,
//                        description,
//                        createdAt
//                );
//
//        // 3. Send real-time update to the customer
//        String customerEmail = order.getUser().getEmail();
//
//        messagingTemplate.convertAndSendToUser(
//                customerEmail,
//                "/queue/shipment-updates",
//                message
//        );
//    }
//}