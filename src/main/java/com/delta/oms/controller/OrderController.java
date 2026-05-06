package com.delta.oms.controller;

import com.delta.oms.dto.request.*;
import com.delta.oms.dto.response.*;
import com.delta.oms.service.IOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('ADMIN', 'SALES', 'INVENTORY_MANAGER')")
public class OrderController {

    private final IOrderService orderService;

    // GET /api/orders - Tìm kiếm đơn hàng có phân trang
    @GetMapping
    public ResponseEntity<PageResponse<OrderSummaryResponse>> searchOrders(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long assignedStaffId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        // Build OrderSearchRequest using Builder pattern
        OrderSearchRequest.OrderSearchRequestBuilder builder = OrderSearchRequest.builder()
                .keyword(keyword)
                .customerId(customerId)
                .assignedStaffId(assignedStaffId)
                .fromDate(fromDate)
                .toDate(toDate)
                .minAmount(minAmount)
                .maxAmount(maxAmount)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDir(sortDir);

        // Convert String to enum for status
        if (status != null && !status.isEmpty()) {
            try {
                builder.status(com.delta.oms.entity.enums.OrderStatus.valueOf(status.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid status value: {}", status);
            }
        }

        // Convert String to enum for paymentStatus
        if (paymentStatus != null && !paymentStatus.isEmpty()) {
            try {
                builder.paymentStatus(com.delta.oms.entity.enums.PaymentStatus.valueOf(paymentStatus.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid paymentStatus value: {}", paymentStatus);
            }
        }

        OrderSearchRequest request = builder.build();

        return ResponseEntity.ok(orderService.searchOrders(request));
    }

    // GET /api/orders/{id} - Lấy chi tiết đơn hàng
    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailResponse> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    // POST /api/orders - Tạo đơn hàng mới
    @PostMapping
    public ResponseEntity<OrderDetailResponse> createOrder(@RequestBody CreateOrderRequest request) {
        return ResponseEntity.ok(orderService.createOrder(request));
    }

    // POST /api/orders/{id}/items - Thêm sản phẩm vào đơn hàng
    @PostMapping("/{id}/items")
    public ResponseEntity<OrderDetailResponse> addOrderItem(
            @PathVariable Long id,
            @RequestBody AddOrderItemRequest request) {
        return ResponseEntity.ok(orderService.addOrderItem(id, request));
    }

    // DELETE /api/orders/{id}/items/{itemId} - Xóa sản phẩm khỏi đơn hàng
    @DeleteMapping("/{id}/items/{itemId}")
    public ResponseEntity<OrderDetailResponse> removeOrderItem(
            @PathVariable Long id,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(orderService.removeOrderItem(id, itemId));
    }

    // POST /api/orders/{id}/confirm - Xác nhận đơn hàng
    @PostMapping("/{id}/confirm")
    public ResponseEntity<OrderDetailResponse> confirmOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.confirmOrder(id));
    }

    // PATCH /api/orders/{id}/status - Cập nhật trạng thái đơn hàng
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderDetailResponse> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody UpdateOrderStatusRequest request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request));
    }

    // POST /api/orders/{id}/cancel - Hủy đơn hàng
    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderDetailResponse> cancelOrder(
            @PathVariable Long id,
            @RequestBody CancelOrderRequest request) {
        return ResponseEntity.ok(orderService.cancelOrder(id, request));
    }

    // PUT /api/orders/{id}/paid-amount - Cập nhật số tiền đã thanh toán
    @PutMapping("/{id}/paid-amount")
    public ResponseEntity<Void> updatePaidAmount(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        orderService.updatePaidAmount(id, amount);
        return ResponseEntity.ok().build();
    }

    // GET /api/orders/customer/{customerId} - Lấy đơn hàng theo khách hàng
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<OrderSummaryResponse>> getOrdersByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(orderService.getOrdersByCustomerId(customerId));
    }

    // GET /api/orders/staff/{staffId} - Lấy đơn hàng theo nhân viên
    @GetMapping("/staff/{staffId}")
    public ResponseEntity<List<OrderSummaryResponse>> getOrdersByStaff(@PathVariable Long staffId) {
        return ResponseEntity.ok(orderService.getOrdersByStaffId(staffId));
    }

    // GET /api/orders/status/{status} - Lấy đơn hàng theo trạng thái
    @GetMapping("/status/{status}")
    public ResponseEntity<List<OrderSummaryResponse>> getOrdersByStatus(@PathVariable String status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    // POST /api/orders/{id}/recalculate - Tính lại tổng tiền
    @PostMapping("/{id}/recalculate")
    public ResponseEntity<Void> recalculateOrderTotals(@PathVariable Long id) {
        orderService.recalculateOrderTotals(id);
        return ResponseEntity.ok().build();
    }

    // GET /api/orders/statistics - Thống kê đơn hàng
    @GetMapping("/statistics")
    public ResponseEntity<OrderStatisticsResponse> getOrderStatistics() {
        return ResponseEntity.ok(orderService.getOrderStatistics());
    }
}
