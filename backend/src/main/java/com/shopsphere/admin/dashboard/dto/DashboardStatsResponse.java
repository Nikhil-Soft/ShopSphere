package com.shopsphere.admin.dashboard.dto;

import com.shopsphere.order.dto.OrderResponse;

import java.math.BigDecimal;
import java.util.List;

public record DashboardStatsResponse(
        long totalOrders,
        long totalProducts,
        long totalCustomers,
        BigDecimal totalOrderValue,
        long pendingOrders,
        long confirmedOrders,
        long processingOrders,
        long shippedOrders,
        long deliveredOrders,
        long cancelledOrders,
        List<OrderResponse> recentOrders
) {}
