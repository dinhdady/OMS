package com.delta.oms.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Request DTO for refunding a payment
 * Contains refund reason and validation
 */
@Data
public class RefundPaymentRequest {
    
    @NotBlank(message = "Refund reason cannot be blank")
    @Size(max = 500, message = "Refund reason must not exceed 500 characters")
    private String reason;
}
