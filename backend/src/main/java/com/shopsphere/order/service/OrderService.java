package com.shopsphere.order.service;

import com.shopsphere.catalog.product.entity.Product;
import com.shopsphere.catalog.product.repository.ProductRepository;
import com.shopsphere.order.dto.*;
import com.shopsphere.order.entity.*;
import com.shopsphere.order.repository.OrderRepository;
import com.shopsphere.user.entity.User;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import com.shopsphere.order.entity.OrderStatus;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderResponse createOrder(
            CreateOrderRequest request,
            User user) {

        Order order = new Order();
        order.setUser(user);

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

        for (OrderItemRequest itemRequest : request.items()) {

            if (itemRequest.quantity() > 10) {
                throw new IllegalArgumentException(
                        "Maximum quantity per product is 10"
                );
            }

            Product product = productRepository
                    .findByIdAndActiveTrue(itemRequest.productId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Product not found or inactive: "
                                            + itemRequest.productId()
                            )
                    );

            BigDecimal unitPrice = product.getPrice();
            BigDecimal lineTotal = unitPrice.multiply(
                    BigDecimal.valueOf(itemRequest.quantity())
            );

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setProductName(product.getName());
            item.setProductSku(product.getSku());
            item.setUnitPrice(unitPrice);
            item.setQuantity(itemRequest.quantity());
            item.setLineTotal(lineTotal);

            order.addItem(item);

            total = total.add(lineTotal);
        }

        order.setTotalAmount(total);

        Order savedOrder = orderRepository.save(order);

        return mapResponse(savedOrder);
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

        return new OrderResponse(
                order.getId(),
                order.getStatus(),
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

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found: " + orderId
                        )
                );

        order.setStatus(newStatus);

        Order updatedOrder = orderRepository.save(order);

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

}
