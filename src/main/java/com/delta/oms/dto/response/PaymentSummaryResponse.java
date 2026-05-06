package com.delta.oms.dto.response;

import com.delta.oms.entity.enums.PaymentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * Response DTO for payment summary of an order
 * Contains payment totals, status, and detailed payment list
 */
@Data
public class PaymentSummaryResponse {
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal debtAmount;
    private PaymentStatus paymentStatus;
    private List<PaymentResponse> payments;
}
