package com.delta.oms.service.impl;

import com.delta.oms.common.security.SecurityUtils;
import com.delta.oms.dto.request.*;
import com.delta.oms.dto.response.*;
import com.delta.oms.dto.InventoryTransactionCreateDto;
import com.delta.oms.common.enums.TransactionType;
import com.delta.oms.entity.*;
import com.delta.oms.entity.enums.OrderStatus;
import com.delta.oms.entity.enums.PaymentStatus;
import com.delta.oms.repository.CustomerRepository;
import com.delta.oms.repository.OrderRepository;
import com.delta.oms.repository.OrderItemRepository;
import com.delta.oms.repository.PaymentRepository;
import com.delta.oms.repository.ProductVariantRepository;
import com.delta.oms.repository.ShipmentRepository;
import com.delta.oms.service.IInventoryTransactionService;
import com.delta.oms.service.IOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderServiceImpl implements IOrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductVariantRepository productVariantRepository;
    private final IInventoryTransactionService inventoryTransactionService;
    private final PaymentRepository paymentRepository;
    private final ShipmentRepository shipmentRepository;

    @Override
    @Transactional
    public OrderDetailResponse createOrder(CreateOrderRequest request) {
        log.info("Creating order for customer: {}", request.getCustomerId());

        Customer customer = customerRepository.findActiveById(request.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Order order = new Order();
        order.setOrderCode(generateOrderCode());
        order.setCustomer(customer);
        order.setStatus(OrderStatus.DRAFT);
        order.setPaymentStatus(PaymentStatus.UNPAID);
        order.setSubtotal(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setDiscountPercent(request.getDiscountPercent() != null ? request.getDiscountPercent() : BigDecimal.ZERO);
        order.setShippingFee(request.getShippingFee() != null ? request.getShippingFee() : BigDecimal.ZERO);
        order.setTotalAmount(BigDecimal.ZERO);
        order.setPaidAmount(BigDecimal.ZERO);
        order.setDebtAmount(BigDecimal.ZERO);
        order.setNote(request.getNote());
        order.setInternalNote(request.getInternalNote());
        order.setCreatedAt(LocalDateTime.now());

        if (request.getAssignedStaffId() != null) {
            User staff = new User();
            staff.setId(request.getAssignedStaffId());
            order.setAssignedStaff(staff);
        }

        Order savedOrder = orderRepository.save(order);

        // Add items from request
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            for (CreateOrderRequest.OrderItemRequest itemReq : request.getItems()) {
                AddOrderItemRequest addItemReq = new AddOrderItemRequest();
                addItemReq.setProductVariantId(itemReq.getProductVariantId());
                addItemReq.setQuantity(itemReq.getQuantity());
                addItemReq.setDiscountAmount(itemReq.getDiscountAmount());
                addOrderItem(savedOrder.getId(), addItemReq);
            }
        }

        // Recalculate totals
        recalculateOrderTotals(savedOrder.getId());

        Order finalOrder = orderRepository.findById(savedOrder.getId()).orElseThrow();
        log.info("Order created with ID: {} and code: {}", finalOrder.getId(), finalOrder.getOrderCode());

        return toDetailResponse(finalOrder);
    }

    @Override
    @Transactional
    public OrderDetailResponse confirmOrder(Long orderId) {
        log.info("Confirming order: {}", orderId);

        Order order = orderRepository.findByIdWithLock(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Force load order items to avoid lazy loading issues
        order.getOrderItems().size();

        if (order.getStatus() != OrderStatus.DRAFT && order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Only DRAFT or PENDING orders can be confirmed");
        }

        if (order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            throw new RuntimeException("Cannot confirm an order without items");
        }

        // Check inventory for all items
        for (OrderItem item : order.getOrderItems()) {
            ProductVariant variant = item.getProductVariant();
            if (variant.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + item.getProductName());
            }
        }

        String currentUser = currentUsername();

        // Reserve inventory through auditable inventory transactions
        for (OrderItem item : order.getOrderItems()) {
            inventoryTransactionService.createExportTransaction(
                    item.getProductVariant().getId(),
                    item.getQuantity(),
                    "Order confirmed: " + order.getOrderCode(),
                    currentUser,
                    "ORDER",
                    order.getId()
            );
        }

        order.setStatus(OrderStatus.CONFIRMED);
        order.setUpdatedAt(LocalDateTime.now());

        Order updatedOrder = orderRepository.save(order);
        log.info("Order confirmed: {}", orderId);

        return toDetailResponse(updatedOrder);
    }

    @Override
    @Transactional
    public OrderDetailResponse updateOrderStatus(Long orderId, UpdateOrderStatusRequest request) {
        log.info("Updating order status: {} to {}", orderId, request.getNewStatus());

        Order order = orderRepository.findByIdWithLock(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        OrderStatus newStatus = request.getNewStatus();
        OrderStatus oldStatus = order.getStatus();

        // Validate status transition
        if (!isValidTransition(oldStatus, newStatus)) {
            throw new RuntimeException(String.format("Invalid status transition from %s to %s",
                    oldStatus, newStatus));
        }

        order.setStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());

        // Handle cancellation
        if (newStatus == OrderStatus.CANCELLED) {
            order.setCancelledAt(LocalDateTime.now());
            order.setCancelledBy(currentUsername());
            order.setCancelReason(request.getCancelReason());

            if (oldStatus == OrderStatus.CONFIRMED || oldStatus == OrderStatus.PROCESSING) {
                for (OrderItem item : order.getOrderItems()) {
                    restockOrderItem(order, item, "Order cancelled via status update");
                }
            }
        }

        if (newStatus == OrderStatus.DELIVERED) {
            order.setCompletedAt(LocalDateTime.now());
        }

        Order updatedOrder = orderRepository.save(order);
        log.info("Order status updated: {} -> {}", orderId, newStatus);

        return toDetailResponse(updatedOrder);
    }

    @Override
    @Transactional
    public OrderDetailResponse cancelOrder(Long orderId, CancelOrderRequest request) {
        log.info("Cancelling order: {} with reason: {}", orderId, request.getCancelReason());

        Order order = orderRepository.findByIdWithLock(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new RuntimeException("Delivered orders cannot be cancelled");
        }

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new RuntimeException("Order is already cancelled");
        }

        // Return inventory to stock if order was confirmed or processing
        OrderStatus currentStatus = order.getStatus();
        if (currentStatus == OrderStatus.CONFIRMED || currentStatus == OrderStatus.PROCESSING) {
            // Force load order items
            order.getOrderItems().size();
            for (OrderItem item : order.getOrderItems()) {
                restockOrderItem(order, item, "Order cancelled");
            }
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());
        order.setCancelledBy(request.getCancelledBy());
        order.setCancelReason(request.getCancelReason());
        order.setUpdatedAt(LocalDateTime.now());

        Order updatedOrder = orderRepository.save(order);
        log.info("Order cancelled: {}", orderId);

        return toDetailResponse(updatedOrder);
    }

    @Override
    @Transactional
    public OrderDetailResponse addOrderItem(Long orderId, AddOrderItemRequest request) {
        log.info("Adding item to order: {} - product variant: {}, quantity: {}",
                orderId, request.getProductVariantId(), request.getQuantity());

        Order order = orderRepository.findByIdWithLock(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.DRAFT && order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Items can only be added to DRAFT or PENDING orders");
        }

        ProductVariant variant = productVariantRepository.findActiveById(request.getProductVariantId())
                .orElseThrow(() -> new RuntimeException("Product variant not found"));

        // Check if item already exists
        OrderItem existingItem = order.getOrderItems().stream()
                .filter(item -> item.getProductVariant().getId().equals(request.getProductVariantId()))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            // Update quantity
            int newQuantity = existingItem.getQuantity() + request.getQuantity();
            existingItem.setQuantity(newQuantity);
            existingItem.setTotalPrice(existingItem.getUnitPrice().multiply(BigDecimal.valueOf(newQuantity)));
            if (request.getDiscountAmount() != null) {
                existingItem.setDiscountAmount(request.getDiscountAmount());
            }
            orderItemRepository.save(existingItem);
        } else {
            // Add new item
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductVariant(variant);
            item.setQuantity(request.getQuantity());
            item.setUnitPrice(variant.getSellingPrice());
            item.setProductName(variant.getProduct().getName());
            item.setSku(variant.getSku());
            item.setDiscountAmount(request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO);
            item.setTotalPrice(variant.getSellingPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
            order.getOrderItems().add(item);
            orderItemRepository.save(item);
        }

        // Recalculate order totals
        recalculateOrderTotals(orderId);

        Order updatedOrder = orderRepository.findById(orderId).orElseThrow();
        log.info("Item added to order: {}", orderId);

        return toDetailResponse(updatedOrder);
    }

    @Override
    @Transactional
    public OrderDetailResponse removeOrderItem(Long orderId, Long orderItemId) {
        log.info("Removing item {} from order: {}", orderItemId, orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.DRAFT && order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Items can only be removed from DRAFT or PENDING orders");
        }

        OrderItem item = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new RuntimeException("Order item not found"));

        if (!item.getOrder().getId().equals(orderId)) {
            throw new RuntimeException("Item does not belong to this order");
        }

        order.getOrderItems().remove(item);
        orderItemRepository.delete(item);

        // Recalculate order totals
        recalculateOrderTotals(orderId);

        Order updatedOrder = orderRepository.findById(orderId).orElseThrow();
        log.info("Item removed from order: {}", orderId);

        return toDetailResponse(updatedOrder);
    }

    @Override
    @Transactional
    public void updatePaidAmount(Long orderId, BigDecimal newPaymentAmount) {
        log.info("Updating paid amount for order: {} to {}", orderId, newPaymentAmount);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        BigDecimal sanitizedAmount = newPaymentAmount.max(BigDecimal.ZERO);
        order.setPaidAmount(sanitizedAmount);
        order.calculateTotals();
        order.updatePaymentStatus();

        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
        log.info("Paid amount updated for order: {}", orderId);
    }

    @Override
    public OrderDetailResponse getOrderById(Long orderId) {
        log.info("Getting order details: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        return toDetailResponse(order);
    }

    @Override
    public PageResponse<OrderSummaryResponse> searchOrders(OrderSearchRequest request) {
        log.info("Searching orders with filters");

        Sort.Direction direction = request.getSortDir() != null && request.getSortDir().equalsIgnoreCase("asc") ?
                Sort.Direction.ASC : Sort.Direction.DESC;
        String sortField = request.getSortBy() != null ? request.getSortBy() : "createdAt";
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(),
                Sort.by(direction, sortField));

        // SỬA: Dùng fromDate và toDate trực tiếp (đã là LocalDateTime)
        LocalDateTime fromDate = request.getFromDate();
        LocalDateTime toDate = request.getToDate();

        // Nếu toDate có nhưng không có giờ, set cuối ngày
        if (toDate != null && toDate.getHour() == 0 && toDate.getMinute() == 0 && toDate.getSecond() == 0) {
            toDate = toDate.withHour(23).withMinute(59).withSecond(59);
        }

        Page<Order> orderPage = orderRepository.searchOrders(
                request.getKeyword(),
                request.getStatus(),
                request.getPaymentStatus(),
                request.getCustomerId(),
                request.getAssignedStaffId(),
                fromDate,
                toDate,
                request.getMinAmount(),
                request.getMaxAmount(),
                pageable
        );

        List<OrderSummaryResponse> summaries = orderPage.getContent().stream()
                .map(this::toSummaryResponse)
                .collect(Collectors.toList());

        PageResponse<OrderSummaryResponse> response = new PageResponse<>();
        response.setContent(summaries);
        response.setPage(orderPage.getNumber());
        response.setSize(orderPage.getSize());
        response.setTotalElements(orderPage.getTotalElements());
        response.setTotalPages(orderPage.getTotalPages());

        return response;
    }

    @Override
    public List<OrderSummaryResponse> getOrdersByCustomerId(Long customerId) {
        log.info("Getting orders for customer: {}", customerId);

        return orderRepository.findByCustomerId(customerId).stream()
                .limit(50)
                .map(this::toSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderSummaryResponse> getOrdersByStaffId(Long staffId) {
        log.info("Getting orders for staff: {}", staffId);

        return orderRepository.findByAssignedStaffId(staffId).stream()
                .map(this::toSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderSummaryResponse> getOrdersByStatus(String status) {
        log.info("Getting orders by status: {}", status);

        OrderStatus orderStatus;
        try {
            orderStatus = OrderStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status: " + status);
        }

        return orderRepository.findByStatus(orderStatus).stream()
                .map(this::toSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void recalculateOrderTotals(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        BigDecimal subtotal = order.getOrderItems().stream()
                .map(item -> {
                    BigDecimal itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    return itemTotal.subtract(item.getDiscountAmount() != null ? item.getDiscountAmount() : BigDecimal.ZERO);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Apply order-level discount
        BigDecimal discountPercent = order.getDiscountPercent() != null ? order.getDiscountPercent() : BigDecimal.ZERO;
        BigDecimal discountAmount = subtotal.multiply(discountPercent)
                .divide(BigDecimal.valueOf(100));

        BigDecimal afterDiscount = subtotal.subtract(discountAmount);
        BigDecimal shippingFee = order.getShippingFee() != null ? order.getShippingFee() : BigDecimal.ZERO;
        BigDecimal total = afterDiscount.add(shippingFee);

        order.setSubtotal(subtotal);
        order.setDiscountAmount(discountAmount);
        order.setTotalAmount(total);
        order.setDebtAmount(total.subtract(order.getPaidAmount() != null ? order.getPaidAmount() : BigDecimal.ZERO));
        order.setUpdatedAt(LocalDateTime.now());

        orderRepository.save(order);
        log.info("Recalculated totals for order: {} - Total: {}", orderId, total);
    }

    @Override
    public OrderStatisticsResponse getOrderStatistics() {
        log.info("Getting order statistics");

        long totalOrders = orderRepository.count();

        BigDecimal totalRevenue = orderRepository.sumTotalAmountByStatus(OrderStatus.DELIVERED);
        BigDecimal averageOrderValue = orderRepository.averageOrderValue();

        OrderStatisticsResponse response = new OrderStatisticsResponse();
        response.setTotalOrders(totalOrders);
        response.setTotalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        response.setAverageOrderValue(averageOrderValue != null ? averageOrderValue : BigDecimal.ZERO);

        return response;
    }

    // ==================== Helper Methods ====================

    private String generateOrderCode() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String currentUsername() {
        return SecurityUtils.getCurrentUsername().orElse("system");
    }

    private void restockOrderItem(Order order, OrderItem item, String note) {
        InventoryTransactionCreateDto dto = new InventoryTransactionCreateDto();
        dto.setProductVariantId(item.getProductVariant().getId());
        dto.setType(TransactionType.RETURN);
        dto.setQuantity(item.getQuantity());
        dto.setReferenceType("ORDER");
        dto.setReferenceId(order.getId());
        dto.setNote(note + ": " + order.getOrderCode());
        inventoryTransactionService.createInventoryTransaction(dto, currentUsername());
    }

    private boolean isValidTransition(OrderStatus from, OrderStatus to) {
        switch (from) {
            case DRAFT:
                return to == OrderStatus.PENDING || to == OrderStatus.CANCELLED;
            case PENDING:
                return to == OrderStatus.CONFIRMED || to == OrderStatus.CANCELLED;
            case CONFIRMED:
                return to == OrderStatus.PROCESSING || to == OrderStatus.CANCELLED;
            case PROCESSING:
                return to == OrderStatus.SHIPPING || to == OrderStatus.CANCELLED;
            case SHIPPING:
                return to == OrderStatus.DELIVERED || to == OrderStatus.CANCELLED;
            case DELIVERED:
                return false;
            case CANCELLED:
                return false;
            case RETURNED:
                return false;
            default:
                return false;
        }
    }

    private OrderDetailResponse toDetailResponse(Order order) {
        OrderDetailResponse response = new OrderDetailResponse();
        response.setId(order.getId());
        response.setOrderCode(order.getOrderCode());
        response.setCustomerId(order.getCustomer().getId());
        // SỬA: Dùng getFullName() method
        response.setCustomerName(order.getCustomer().getFullName());
        response.setCustomerEmail(order.getCustomer().getEmail());
        response.setAssignedStaffId(order.getAssignedStaff() != null ? order.getAssignedStaff().getId() : null);
        response.setAssignedStaffName(order.getAssignedStaff() != null ? order.getAssignedStaff().getFullName() : null);
        response.setSubtotal(order.getSubtotal());
        response.setDiscountAmount(order.getDiscountAmount());
        response.setDiscountPercent(order.getDiscountPercent());
        response.setShippingFee(order.getShippingFee());
        response.setTotalAmount(order.getTotalAmount());
        response.setPaidAmount(order.getPaidAmount());
        response.setDebtAmount(order.getDebtAmount());
        response.setStatus(order.getStatus());
        response.setPaymentStatus(order.getPaymentStatus());
        response.setNote(order.getNote());
        response.setInternalNote(order.getInternalNote());
        response.setCancelledAt(order.getCancelledAt());
        response.setCancelledBy(order.getCancelledBy());
        response.setCancelReason(order.getCancelReason());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        response.setCreatedBy(order.getCreatedBy());
        response.setUpdatedBy(order.getUpdatedBy());

        if (order.getOrderItems() != null) {
            List<OrderItemResponse> items = order.getOrderItems().stream()
                    .map(this::toOrderItemResponse)
                    .collect(Collectors.toList());
            response.setItems(items);
        }

        List<PaymentResponse> payments = paymentRepository.findByOrderIdOrderByCreatedAtDesc(order.getId()).stream()
                .map(this::toPaymentResponse)
                .collect(Collectors.toList());
        response.setPayments(payments);

        shipmentRepository.findByOrderId(order.getId())
                .map(this::toShipmentResponse)
                .ifPresent(response::setShipment);

        return response;
    }

    private OrderItemResponse toOrderItemResponse(OrderItem item) {
        OrderItemResponse response = new OrderItemResponse();
        response.setId(item.getId());
        response.setOrderId(item.getOrder().getId());
        response.setProductVariantId(item.getProductVariant().getId());
        response.setProductName(item.getProductName());
        response.setProductSku(item.getSku());
        response.setQuantity(item.getQuantity());
        response.setUnitPrice(item.getUnitPrice());
        response.setDiscountAmount(item.getDiscountAmount());
        response.setTotalPrice(item.getTotalPrice());
        return response;
    }

    private OrderSummaryResponse toSummaryResponse(Order order) {
        OrderSummaryResponse response = new OrderSummaryResponse();
        response.setId(order.getId());
        response.setOrderCode(order.getOrderCode());
        response.setCustomerId(order.getCustomer().getId());
        response.setCustomerName(order.getCustomer().getFullName());
        response.setStatus(order.getStatus());
        response.setPaymentStatus(order.getPaymentStatus());
        response.setTotalAmount(order.getTotalAmount());
        response.setPaidAmount(order.getPaidAmount());
        response.setDebtAmount(order.getDebtAmount());
        response.setItemCount(order.getOrderItems() != null ? order.getOrderItems().size() : 0);
        response.setCreatedAt(order.getCreatedAt());
        return response;
    }

    private PaymentResponse toPaymentResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setOrderId(payment.getOrder().getId());
        response.setAmount(payment.getAmount());
        response.setMethod(payment.getMethod());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setTransactionId(payment.getTransactionId());
        response.setNote(payment.getNote());
        response.setRefundReason(payment.getRefundReason());
        response.setPaidAt(payment.getPaidAt());
        response.setRefundedAt(payment.getRefundedAt());
        response.setCreatedAt(payment.getCreatedAt());
        response.setCreatedBy(payment.getCreatedBy());
        return response;
    }

    private ShipmentResponse toShipmentResponse(Shipment shipment) {
        ShipmentResponse response = new ShipmentResponse();
        response.setId(shipment.getId());
        response.setOrderId(shipment.getOrder().getId());
        response.setTrackingNumber(shipment.getTrackingNumber());
        response.setCarrier(shipment.getCarrier());
        response.setStatus(shipment.getStatus());
        response.setNote(shipment.getNote());
        response.setShippedAt(shipment.getShippedAt());
        response.setEstimatedDelivery(shipment.getEstimatedDelivery());
        response.setActualDelivery(shipment.getActualDelivery());
        response.setDeliveredBy(shipment.getDeliveredBy());
        response.setCreatedAt(shipment.getCreatedAt());
        response.setCreatedBy(shipment.getCreatedBy());
        return response;
    }
}
