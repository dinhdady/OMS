package com.delta.oms.dto.response;

import com.delta.oms.entity.enums.OrderStatus;
import com.delta.oms.entity.enums.PaymentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderSummaryResponse {
    private Long id;
    private String orderCode;
    private Long customerId;
    private String customerName;
    private String customerEmail;
    private Long assignedStaffId;
    private String assignedStaffName;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal debtAmount;
    private OrderStatus status;
    private PaymentStatus paymentStatus;
    private Integer itemCount;
    private LocalDateTime createdAt;
    
    // For display purposes
    private String statusDisplay;
    private String paymentStatusDisplay;
    private Boolean isOverdue;
}
