package com.delta.oms.dto.request;

import com.delta.oms.common.enums.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Request DTO for creating a new payment
 * Contains payment details and order reference
 */
@Data
@Getter @Setter
public class CreatePaymentRequest {
    
    @NotNull(message = "Order ID cannot be null")
    private Long orderId;
    
    @NotNull(message = "Payment amount cannot be null")
    @DecimalMin(value = "0.01", message = "Amount must be at least 0.01")
    private BigDecimal amount;
    
    @NotNull(message = "Payment method cannot be null")
    private PaymentMethod method;
    
    private String transactionRef;
    
    private String note;
}
