package com.delta.oms.dto.response;

import com.delta.oms.common.enums.PaymentMethod;
import com.delta.oms.entity.enums.PaymentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentResponse {
    private Long id;
    private Long orderId;
    private BigDecimal amount;
    private PaymentMethod method;
    private PaymentStatus paymentStatus;
    private String transactionId;
    private String note;
    private String refundReason;
    private LocalDateTime paidAt;
    private LocalDateTime refundedAt;
    private LocalDateTime createdAt;
    private String createdBy;
}
