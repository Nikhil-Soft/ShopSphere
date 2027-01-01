package com.shopsphere.order.service;

import com.shopsphere.catalog.product.entity.Product;
import com.shopsphere.catalog.product.repository.ProductRepository;
import com.shopsphere.notification.service.ShipmentUpdatePublisher;
import com.shopsphere.order.dto.*;
import com.shopsphere.order.entity.*;
import com.shopsphere.order.repository.OrderRepository;
import com.shopsphere.user.entity.User;
import com.shopsphere.coupon.service.CouponService;
import com.shopsphere.coupon.dto.CouponValidationResponse;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import java.time.LocalDateTime;
import com.shopsphere.order.dto.UpdateShipmentRequest;

import com.shopsphere.order.repository.ShipmentHistoryRepository;
import com.shopsphere.order.entity.ShipmentHistory;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CouponService couponService;
    private final ShipmentHistoryRepository shipmentHistoryRepository;
    private final ShipmentUpdatePublisher shipmentUpdatePublisher;

    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            CouponService couponService,
            ShipmentHistoryRepository shipmentHistoryRepository,
            ShipmentUpdatePublisher shipmentUpdatePublisher) {

        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.couponService = couponService;
        this.shipmentHistoryRepository = shipmentHistoryRepository;
        this.shipmentUpdatePublisher = shipmentUpdatePublisher;
    }

    // Create order and deduct inventory
    @Transactional
    public OrderResponse createOrder(
            CreateOrderRequest request,
            User user) {

        validateShippingAddress(request);

        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException(
                    "Order must contain at least one product"
            );
        }

        Order order = new Order();
        order.setUser(user);

        order.setPaymentMethod(PaymentMethod.COD);
        order.setPaymentStatus(PaymentStatus.PENDING);

        order.setShippingFirstName(request.shippingFirstName().trim());
        order.setShippingLastName(request.shippingLastName());
        order.setShippingPhone(request.shippingPhone().trim());
        order.setShippingAddressLine1(request.shippingAddressLine1().trim());
        order.setShippingAddressLine2(request.shippingAddressLine2());
        order.setShippingCity(request.shippingCity().trim());
        order.setShippingState(request.shippingState().trim());
        order.setShippingPostalCode(request.shippingPostalCode().trim());
        order.setShippingCountry(request.shippingCountry().trim());

        BigDecimal total = BigDecimal.ZERO;

        /*
         * Lock products in ascending ID order.
         * This helps reduce deadlocks when concurrent orders
         * contain multiple products in different request orders.
         */
        List<OrderItemRequest> sortedItems = request.items()
                .stream()
                .sorted((a, b) ->
                        Long.compare(a.productId(), b.productId()))
                .toList();

        for (OrderItemRequest itemRequest : sortedItems) {

            Integer quantity = itemRequest.quantity();

            if (quantity == null || quantity < 1) {
                throw new IllegalArgumentException(
                        "Product quantity must be at least 1"
                );
            }

            if (quantity > 10) {
                throw new IllegalArgumentException(
                        "Maximum quantity per product is 10"
                );
            }

            // Lock the product row until this transaction completes.
            Product product = productRepository
                    .findActiveByIdForUpdate(itemRequest.productId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Product not found or inactive: "
                                            + itemRequest.productId()
                            )
                    );

            Integer availableStock = product.getStockQuantity();

            if (availableStock == null || availableStock < quantity) {
                throw new IllegalArgumentException(
                        "Insufficient stock for product: "
                                + product.getName()
                                + ". Available stock: "
                                + (availableStock == null ? 0 : availableStock)
                );
            }

            // Deduct inventory.
            product.setStockQuantity(availableStock - quantity);

            BigDecimal unitPrice = product.getPrice();

            BigDecimal lineTotal = unitPrice.multiply(
                    BigDecimal.valueOf(quantity)
            );

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setProductName(product.getName());
            item.setProductSku(product.getSku());
            item.setUnitPrice(unitPrice);
            item.setQuantity(quantity);
            item.setLineTotal(lineTotal);

            order.addItem(item);

            total = total.add(lineTotal);
        }

//        order.setTotalAmount(total);

        // Original subtotal calculated using database product prices.
        BigDecimal subtotal = total.setScale(2, RoundingMode.HALF_UP);

        BigDecimal discount = BigDecimal.ZERO;
        String appliedCouponCode = null;

        if (request.couponCode() != null
                && !request.couponCode().isBlank()) {

            CouponValidationResponse couponResult =
                    couponService.applyCouponForOrder(
                            request.couponCode(),
                            subtotal
                    );

            discount = couponResult.discountAmount();
            appliedCouponCode = couponResult.code();

            total = couponResult.totalAfterDiscount();
        }

        // Save complete order pricing information.
        order.setSubtotalAmount(subtotal);
        order.setDiscountAmount(discount);
        order.setCouponCode(appliedCouponCode);
        order.setTotalAmount(total);

        /*
         * Product updates and order creation participate
         * in the same transaction.
         */
        Order savedOrder = orderRepository.save(order);

        // Record initial order status.
        recordShipmentHistory(
                savedOrder,
                OrderStatus.PENDING,
                "Order placed successfully."
        );

        return mapResponse(savedOrder);
    }


    @Transactional
    public OrderResponse cancelOrder(Long orderId, User user) {

        // Lock the order and verify ownership.
        Order order = orderRepository
                .findByIdAndUserIdForUpdate(orderId, user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found: " + orderId
                        )
                );

        // Only pending orders can be cancelled.
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending orders can be cancelled"
            );
        }

        // Do not cancel an order whose COD payment is already collected.
        if (order.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new IllegalArgumentException(
                    "This order cannot be cancelled because payment is already collected. "
                            + "Refund handling is required."
            );
        }

        // Restore stock in consistent product ID order.
        List<OrderItem> items = order.getItems()
                .stream()
                .sorted((a, b) ->
                        Long.compare(
                                a.getProduct().getId(),
                                b.getProduct().getId()
                        ))
                .toList();

        for (OrderItem item : items) {

            Product product = productRepository
                    .findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Product not found: "
                                            + item.getProduct().getId()
                            )
                    );

            int currentStock = product.getStockQuantity() == null
                    ? 0
                    : product.getStockQuantity();

            int restoredStock;

            try {
                restoredStock = Math.addExact(
                        currentStock,
                        item.getQuantity()
                );
            } catch (ArithmeticException exception) {
                throw new IllegalArgumentException(
                        "Stock quantity overflow for product: "
                                + product.getName()
                );
            }

            product.setStockQuantity(restoredStock);
        }

        // Restore coupon usage if this order used a coupon.
        if (order.getCouponCode() != null
                && !order.getCouponCode().isBlank()
                && order.getDiscountAmount() != null
                && order.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {

            couponService.releaseCouponUsage(order.getCouponCode());
        }

        // Change status only after inventory and coupon restoration succeed.
        order.setStatus(OrderStatus.CANCELLED);

        Order cancelledOrder = orderRepository.save(order);

        recordShipmentHistory(
                cancelledOrder,
                OrderStatus.CANCELLED,
                "Order has been cancelled."
        );

        return mapResponse(cancelledOrder);
    }


    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(User user) {

        return orderRepository
                .findByUser_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getMyOrder(Long orderId, User user) {

        Order order = orderRepository
                .findByIdAndUser_Id(orderId, user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found: " + orderId
                        )
                );

        return mapResponse(order);
    }

    private OrderResponse mapResponse(Order order) {

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProductName(),
                        item.getProductSku(),
                        item.getUnitPrice(),
                        item.getQuantity(),
                        item.getLineTotal()
                ))
                .toList();

        List<ShipmentHistoryResponse> shipmentHistory =
                shipmentHistoryRepository
                        .findByOrder_IdOrderByCreatedAtAsc(order.getId())
                        .stream()
                        .map(history -> new ShipmentHistoryResponse(
                                history.getId(),
                                history.getStatus(),
                                history.getDescription(),
                                history.getCreatedAt()
                        ))
                        .toList();

        return new OrderResponse(
                order.getId(),
                order.getStatus(),
                order.getPaymentMethod(),
                order.getPaymentStatus(),
                order.getSubtotalAmount(),
                order.getDiscountAmount(),
                order.getCouponCode(),
                order.getTotalAmount(),
                order.getShippingFirstName(),
                order.getShippingLastName(),
                order.getShippingPhone(),
                order.getShippingAddressLine1(),
                order.getShippingAddressLine2(),
                order.getShippingCity(),
                order.getShippingState(),
                order.getShippingPostalCode(),
                order.getShippingCountry(),

                order.getCourierName(),
                order.getTrackingNumber(),
                order.getShippedAt(),
                order.getDeliveredAt(),
                order.getEstimatedDeliveryAt(),

                shipmentHistory,

                items,
                order.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderForAdmin(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found: " + orderId
                        )
                );

        return mapResponse(order);
    }

    @Transactional
    public OrderResponse updateOrderStatus(
            Long orderId,
            OrderStatus newStatus) {

//        Order order = orderRepository.findById(orderId)
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found: " + orderId
                        )
                );

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Order status cannot be null"
            );
        }

        // Cancellation must use the dedicated cancellation workflow.
        if (newStatus == OrderStatus.CANCELLED
                && order.getStatus() != OrderStatus.CANCELLED) {

            throw new IllegalArgumentException(
                    "Use the order cancellation workflow to cancel an order"
            );
        }

        // Capture previous status before updating.
        OrderStatus previousStatus = order.getStatus();

        // Record shipment timestamp.
        if (newStatus == OrderStatus.SHIPPED
                && order.getShippedAt() == null) {

            order.setShippedAt(LocalDateTime.now());
        }

        // Record delivery timestamp.
        if (newStatus == OrderStatus.DELIVERED
                && order.getDeliveredAt() == null) {

            order.setDeliveredAt(LocalDateTime.now());
        }

        order.setStatus(newStatus);

        Order updatedOrder = orderRepository.save(order);

        // Record shipment history only when status changes.
        if (previousStatus != newStatus) {

            recordShipmentHistory(
                    updatedOrder,
                    newStatus,
                    "Order status updated to " + newStatus.name() + "."
            );
        }

        return mapResponse(updatedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getRecentOrders() {
        return orderRepository.findTop5ByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersForCustomer(Long customerId) {

        return orderRepository
                .findByUser_IdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(this::mapResponse)
                .toList();
    }

    @Transactional
    public OrderResponse markCodPaymentAsPaid(Long orderId) {

//        Order order = orderRepository.findById(orderId)
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found: " + orderId
                        )
                );

        if (order.getPaymentMethod() != PaymentMethod.COD) {
            throw new IllegalArgumentException(
                    "Only COD orders can be marked as paid"
            );
        }

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new IllegalArgumentException(
                    "Payment is already marked as PAID"
            );
        }

        order.setPaymentStatus(PaymentStatus.PAID);

        Order updatedOrder = orderRepository.save(order);

        return mapResponse(updatedOrder);
    }

//    @Transactional
//    public OrderResponse updateShipment(
//            Long orderId,
//            UpdateShipmentRequest request) {
//
//        Order order = orderRepository.findByIdForUpdate(orderId)
//                .orElseThrow(() ->
//                        new IllegalArgumentException(
//                                "Order not found: " + orderId
//                        )
//                );
//
//        if (order.getStatus() == OrderStatus.CANCELLED) {
//            throw new IllegalArgumentException(
//                    "Cannot update shipment for a cancelled order"
//            );
//        }
//
//        if (order.getStatus() == OrderStatus.DELIVERED) {
//            throw new IllegalArgumentException(
//                    "Cannot update shipment for an already delivered order"
//            );
//        }
//
//        OrderStatus newStatus = request.status();
//
//        if (newStatus != OrderStatus.SHIPPED
//                && newStatus != OrderStatus.OUT_FOR_DELIVERY
//                && newStatus != OrderStatus.DELIVERED) {
//
//            throw new IllegalArgumentException(
//                    "Shipment status must be SHIPPED, OUT_FOR_DELIVERY or DELIVERED"
//            );
//        }
//
//        if (order.getShippedAt() == null) {
//            order.setShippedAt(LocalDateTime.now());
//        }
//
//        if (newStatus == OrderStatus.DELIVERED) {
//            order.setDeliveredAt(LocalDateTime.now());
//        }
//
//        order.setCourierName(request.courierName().trim());
//        order.setTrackingNumber(request.trackingNumber().trim());
//        order.setEstimatedDeliveryAt(request.estimatedDeliveryAt());
//        order.setStatus(newStatus);
//
//        Order updatedOrder = orderRepository.save(order);
//
//        return mapResponse(updatedOrder);
//    }

    @Transactional
    public OrderResponse updateShipment(
            Long orderId,
            UpdateShipmentRequest request) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found: " + orderId
                        )
                );

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Cannot update shipment for a cancelled order"
            );
        }

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalArgumentException(
                    "Cannot update shipment for an already delivered order"
            );
        }

        OrderStatus newStatus = request.status();

        if (newStatus != OrderStatus.SHIPPED
                && newStatus != OrderStatus.OUT_FOR_DELIVERY
                && newStatus != OrderStatus.DELIVERED) {

            throw new IllegalArgumentException(
                    "Shipment status must be SHIPPED, OUT_FOR_DELIVERY or DELIVERED"
            );
        }

        OrderStatus previousStatus = order.getStatus();

        if (order.getShippedAt() == null) {
            order.setShippedAt(LocalDateTime.now());
        }

        if (newStatus == OrderStatus.DELIVERED
                && order.getDeliveredAt() == null) {

            order.setDeliveredAt(LocalDateTime.now());
        }

        order.setCourierName(request.courierName().trim());
        order.setTrackingNumber(request.trackingNumber().trim());
        order.setEstimatedDeliveryAt(request.estimatedDeliveryAt());
        order.setStatus(newStatus);

        Order updatedOrder = orderRepository.save(order);

        // Record history only when the status actually changes.
        if (previousStatus != newStatus) {

            String description = switch (newStatus) {
                case SHIPPED ->
                        "Order has been handed over to the courier.";

                case OUT_FOR_DELIVERY ->
                        "Order is out for delivery.";

                case DELIVERED ->
                        "Order has been delivered successfully.";

                default ->
                        "Shipment status updated.";
            };

            recordShipmentHistory(
                    updatedOrder,
                    newStatus,
                    description
            );
        }

        return mapResponse(updatedOrder);
    }

    private void recordShipmentHistory(
            Order order,
            OrderStatus status,
            String description) {

        ShipmentHistory history = new ShipmentHistory();

        history.setOrder(order);
        history.setStatus(status);
        history.setDescription(description);

        ShipmentHistory savedHistory =
                shipmentHistoryRepository.save(history);

        shipmentUpdatePublisher.publish(
                order,
                status,
                description,
                savedHistory.getCreatedAt()
        );
    }

    private void validateShippingAddress(CreateOrderRequest request) {

        if (request.shippingFirstName() == null
                || request.shippingFirstName().isBlank()) {
            throw new IllegalArgumentException(
                    "Shipping first name is required"
            );
        }

        if (request.shippingPhone() == null
                || request.shippingPhone().isBlank()) {
            throw new IllegalArgumentException(
                    "Shipping phone number is required"
            );
        }

        if (request.shippingAddressLine1() == null
                || request.shippingAddressLine1().isBlank()) {
            throw new IllegalArgumentException(
                    "Shipping address is required"
            );
        }

        if (request.shippingCity() == null
                || request.shippingCity().isBlank()) {
            throw new IllegalArgumentException(
                    "Shipping city is required"
            );
        }

        if (request.shippingState() == null
                || request.shippingState().isBlank()) {
            throw new IllegalArgumentException(
                    "Shipping state is required"
            );
        }

        if (request.shippingPostalCode() == null
                || request.shippingPostalCode().isBlank()) {
            throw new IllegalArgumentException(
                    "Shipping postal code is required"
            );
        }

        if (request.shippingCountry() == null
                || request.shippingCountry().isBlank()) {
            throw new IllegalArgumentException(
                    "Shipping country is required"
            );
        }
    }
}
