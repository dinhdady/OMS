package com.delta.oms.service;

import com.delta.oms.dto.request.*;
import com.delta.oms.dto.response.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Interface for Order Service - defines all business operations for order management
 * This follows the Interface Segregation Principle and allows for easy testing and mocking
 */
public interface IOrderService {

    /**
     * Creates a new order with DRAFT status
     * Validates customer, staff, and products but doesn't check inventory yet
     * Inventory is only reserved when order is confirmed
     */
    OrderDetailResponse createOrder(CreateOrderRequest request);

    /**
     * Confirms an order and reserves inventory
     * Uses pessimistic locking to prevent race conditions on stock updates
     * Creates inventory transactions for stock changes
     */
    OrderDetailResponse confirmOrder(Long orderId);

    /**
     * Updates order status following state machine rules
     * Validates status transitions to maintain order lifecycle integrity
     */
    OrderDetailResponse updateOrderStatus(Long orderId, UpdateOrderStatusRequest request);

    /**
     * Cancels an order and returns inventory to stock
     * Only allowed for orders that haven't been delivered yet
     * Creates inventory transactions for stock restoration
     */
    OrderDetailResponse cancelOrder(Long orderId, CancelOrderRequest request);

    /**
     * Adds items to an order in DRAFT status
     * Recalculates order totals automatically
     */
    OrderDetailResponse addOrderItem(Long orderId, AddOrderItemRequest request);

    /**
     * Removes an item from an order in DRAFT status
     * Ensures order has at least one item after removal
     */
    OrderDetailResponse removeOrderItem(Long orderId, Long orderItemId);

    /**
     * Updates paid amount when payment is processed
     * Called by PaymentService to maintain payment status
     * Uses pessimistic locking to prevent concurrent payment issues
     */
    void updatePaidAmount(Long orderId, BigDecimal newPaymentAmount);

    /**
     * Gets detailed order information with all related data
     * Uses JOIN FETCH for optimal performance
     */
    OrderDetailResponse getOrderById(Long orderId);

    /**
     * Searches orders with multiple filters
     * Uses Specification pattern for flexible querying
     * Returns paginated results for large datasets
     */
    PageResponse<OrderSummaryResponse> searchOrders(OrderSearchRequest request);

    /**
     * Gets orders by customer ID for customer portal
     * Returns recent orders with basic information
     */
    List<OrderSummaryResponse> getOrdersByCustomerId(Long customerId);

    /**
     * Gets orders assigned to staff member
     * Used for staff dashboard and workload management
     */
    List<OrderSummaryResponse> getOrdersByStaffId(Long staffId);

    /**
     * Gets orders by status for reporting
     * Used for analytics and operational monitoring
     */
    List<OrderSummaryResponse> getOrdersByStatus(String status);

    /**
     * Calculates order totals - used internally by other methods
     * This is exposed for testing purposes
     */
    void recalculateOrderTotals(Long orderId);

    /**
     * Gets order statistics for dashboard
     * Returns counts by status, revenue metrics, etc.
     */
    OrderStatisticsResponse getOrderStatistics();
}
