package com.delta.oms.dto.response;

import com.delta.oms.entity.enums.OrderStatus;
import com.delta.oms.entity.enums.PaymentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class OrderStatisticsResponse {
    private Map<OrderStatus, Long> ordersByStatus;
    private Map<PaymentStatus, Long> ordersByPaymentStatus;
    private Long totalOrders;
    private BigDecimal totalRevenue;
    private BigDecimal totalDebt;
    private BigDecimal averageOrderValue;
    private Long ordersThisMonth;
    private Long ordersLastMonth;
    private BigDecimal revenueThisMonth;
    private BigDecimal revenueLastMonth;
    private Double growthRate;
    private Map<String, Long> topProducts;
    private Map<String, BigDecimal> revenueByMonth;
}
