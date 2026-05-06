package com.delta.oms.mapper;

import com.delta.oms.dto.request.CreateOrderItemRequest;
import com.delta.oms.dto.request.UpdateOrderStatusRequest;
import com.delta.oms.dto.response.*;
import com.delta.oms.entity.*;
import org.mapstruct.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * MapStruct mapper for Order entities and DTOs
 * Provides automatic mapping between entities and DTOs with custom logic
 * Follows best practices for separation of concerns
 */
@Mapper(
        componentModel = "spring",
        uses = {CustomerMapper.class, UserMapper.class, ProductVariantMapper.class},
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface OrderMapper {

    /**
     * Maps Order entity to OrderDetailResponse
     * Includes all related entities for detailed view
     */
    @Mapping(target = "customerName", source = "customer.fullName")
    @Mapping(target = "customerEmail", source = "customer.email")
    @Mapping(target = "assignedStaffName", source = "assignedStaff.fullName")
    @Mapping(target = "items", source = "orderItems")
    @Mapping(target = "payments", source = "payments")
    @Mapping(target = "shipment", source = "shipment")
    @Mapping(target = "shippingAddressSnapshot", expression = "java(mapShippingAddressSnapshot(order.getShippingAddressSnapshot()))")
    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "assignedStaffId", source = "assignedStaff.id")
    @Mapping(target = "note", source = "note")
    @Mapping(target = "shippingFee", source = "shippingFee")
    @Mapping(target = "discountPercent", source = "discountPercent")
    @Mapping(target = "paymentStatus", source = "paymentStatus")
    OrderDetailResponse toDetailResponse(Order order);

    /**
     * Maps Order entity to OrderSummaryResponse
     * Includes summary information for list views
     */
    @Mapping(target = "customerName", source = "customer.fullName")
    @Mapping(target = "customerEmail", source = "customer.email")
    @Mapping(target = "assignedStaffName", source = "assignedStaff.fullName")
    @Mapping(target = "itemCount", expression = "java(order.getOrderItems() != null ? order.getOrderItems().size() : 0)")
    @Mapping(target = "statusDisplay", expression = "java(getStatusDisplay(order.getStatus()))")
    @Mapping(target = "paymentStatusDisplay", expression = "java(getPaymentStatusDisplay(order.getPaymentStatus()))")
    @Mapping(target = "isOverdue", expression = "java(calculateIsOverdue(order))")
    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "assignedStaffId", source = "assignedStaff.id")
    @Mapping(target = "paymentStatus", source = "paymentStatus")
    OrderSummaryResponse toSummaryResponse(Order order);

    /**
     * Maps list of Order entities to list of OrderSummaryResponse
     */
    List<OrderSummaryResponse> toSummaryResponseList(List<Order> orders);

    /**
     * Maps OrderItem entity to OrderItemResponse
     * Includes product information snapshots
     */
    @Mapping(target = "orderId", source = "order.id")
    @Mapping(target = "productVariantId", source = "productVariant.id")
    @Mapping(target = "productName", source = "productName")
    @Mapping(target = "productSku", source = "sku")
    @Mapping(target = "variantName", source = "productVariant.variantName")
    @Mapping(target = "discountAmount", source = "discountAmount")
    @Mapping(target = "totalPrice", source = "totalPrice")
    OrderItemResponse toItemResponse(OrderItem orderItem);

    /**
     * Maps list of OrderItem entities to list of OrderItemResponse
     */
    List<OrderItemResponse> toItemResponseList(List<OrderItem> orderItems);

    /**
     * Maps Payment entity to PaymentResponse
     */
    @Mapping(target = "orderId", source = "order.id")
    @Mapping(target = "paymentStatus", source = "paymentStatus")
    PaymentResponse toPaymentResponse(Payment payment);

    /**
     * Maps list of Payment entities to list of PaymentResponse
     */
    List<PaymentResponse> toPaymentResponseList(List<Payment> payments);

    /**
     * Maps Shipment entity to ShipmentResponse
     */
    @Mapping(target = "orderId", source = "order.id")
    ShipmentResponse toShipmentResponse(Shipment shipment);

    /**
     * Custom mapping for shipping address snapshot
     * Deserializes JSON string to response object
     */
    default ShippingAddressSnapshotResponse mapShippingAddressSnapshot(String jsonSnapshot) {
        if (jsonSnapshot == null || jsonSnapshot.trim().isEmpty()) {
            return null;
        }

        try {
            ShippingAddressSnapshotResponse response = new ShippingAddressSnapshotResponse();
            response.setFullAddress(jsonSnapshot);
            return response;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Gets display text for order status
     */
    default String getStatusDisplay(com.delta.oms.entity.enums.OrderStatus status) {
        if (status == null) return "Unknown";
        return status.name().charAt(0) + status.name().substring(1).toLowerCase();
    }

    /**
     * Gets display text for payment status
     */
    default String getPaymentStatusDisplay(com.delta.oms.entity.enums.PaymentStatus status) {
        if (status == null) return "Unknown";
        return status.name().charAt(0) + status.name().substring(1).toLowerCase();
    }

    /**
     * Calculates if order is overdue
     * Order is overdue if not fully paid and created more than 30 days ago
     */
    default boolean calculateIsOverdue(Order order) {
        if (order == null || order.getCreatedAt() == null) {
            return false;
        }

        boolean notCancelled = !com.delta.oms.entity.enums.OrderStatus.CANCELLED.equals(order.getStatus());
        boolean hasDebt = order.getPaidAmount().compareTo(order.getTotalAmount()) < 0;
        boolean isOld = order.getCreatedAt().isBefore(java.time.LocalDateTime.now().minusDays(30));

        return notCancelled && hasDebt && isOld;
    }

    /**
     * Updates Order entity from UpdateOrderStatusRequest
     */
    @Mapping(target = "orderCode", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "assignedStaff", ignore = true)
    @Mapping(target = "subtotal", ignore = true)
    @Mapping(target = "taxAmount", ignore = true)
    @Mapping(target = "shippingCost", ignore = true)
    @Mapping(target = "discountAmount", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "shippingAddressSnapshot", ignore = true)
    @Mapping(target = "billingAddress", ignore = true)
    @Mapping(target = "internalNote", source = "note")
    @Mapping(target = "paidAmount", ignore = true)
    @Mapping(target = "debtAmount", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    @Mapping(target = "cancelledAt", ignore = true)
    @Mapping(target = "cancelledBy", ignore = true)
    @Mapping(target = "cancelReason", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    @Mapping(target = "payments", ignore = true)
    @Mapping(target = "shipment", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "note", ignore = true)
    @Mapping(target = "status", source = "newStatus")
    @Mapping(target = "paymentStatus", ignore = true)
    @Mapping(target = "shippingFee", ignore = true)
    @Mapping(target = "discountPercent", ignore = true)
    void updateOrderFromStatusRequest(@MappingTarget Order order, UpdateOrderStatusRequest request);

    /**
     * Creates OrderItem from request data
     * Used when adding items to orders
     */
    /**
     * Creates OrderItem from request data
     * Used when adding items to orders
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "productVariant", source = "productVariant")
    @Mapping(target = "discountAmount", source = "itemRequest.discountAmount")
    @Mapping(target = "productName", source = "productVariant.product.name")
    @Mapping(target = "sku", source = "productVariant.sku")
    @Mapping(target = "quantity", source = "itemRequest.quantity")
    @Mapping(target = "unitPrice", source = "productVariant.sellingPrice")
    @Mapping(target = "totalPrice", expression = "java(calculateTotalPrice(itemRequest.getQuantity(), productVariant.getSellingPrice(), itemRequest.getDiscountAmount()))")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    OrderItem createOrderItemFromRequest(CreateOrderItemRequest itemRequest, ProductVariant productVariant);

    // Thêm default method helper để tính totalPrice
    default BigDecimal calculateTotalPrice(Integer quantity, BigDecimal unitPrice, BigDecimal discountAmount) {
        if (quantity == null || unitPrice == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        if (discountAmount != null) {
            subtotal = subtotal.subtract(discountAmount);
        }

        return subtotal.max(BigDecimal.ZERO);
    }}