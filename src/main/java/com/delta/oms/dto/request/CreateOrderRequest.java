package com.delta.oms.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Data
@Getter
@Setter
public class CreateOrderRequest {
    
    @NotNull(message = "Customer ID is required")
    private Long customerId;

    private Long assignedStaffId;

    @NotNull(message = "Shipping address ID is required")
    private Long shippingAddressId;

    @DecimalMin(value = "0.0", message = "Shipping fee cannot be negative")
    private BigDecimal shippingFee = BigDecimal.ZERO;

    @DecimalMin(value = "0.0", message = "Discount percent cannot be negative")
    private BigDecimal discountPercent = BigDecimal.ZERO;

    private String note;

    private String internalNote;

    @NotEmpty(message = "Order must have at least one item")
    @Valid
    private List<OrderItemRequest> items;

    @Data
    public static class OrderItemRequest {
        @NotNull(message = "Product variant ID is required")
        private Long productVariantId;

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be positive")
        private Integer quantity;

        @DecimalMin(value = "0.0", message = "Discount amount cannot be negative")
        private BigDecimal discountAmount = BigDecimal.ZERO;
    }
}
