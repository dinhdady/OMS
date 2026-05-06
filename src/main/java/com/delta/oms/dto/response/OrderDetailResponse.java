package com.delta.oms.dto.response;

import com.delta.oms.entity.enums.OrderStatus;
import com.delta.oms.entity.enums.PaymentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDetailResponse {
    private Long id;
    private String orderCode;
    private Long customerId;
    private String customerName;
    private String customerEmail;
    private Long assignedStaffId;
    private String assignedStaffName;
    private ShippingAddressSnapshotResponse shippingAddressSnapshot;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal discountPercent;
    private BigDecimal shippingFee;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal debtAmount;
    private OrderStatus status;
    private PaymentStatus paymentStatus;
    private String note;
    private String internalNote;
    private LocalDateTime cancelledAt;
    private String cancelledBy;
    private String cancelReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    
    private List<OrderItemResponse> items;
    private List<PaymentResponse> payments;
    private ShipmentResponse shipment;
}
