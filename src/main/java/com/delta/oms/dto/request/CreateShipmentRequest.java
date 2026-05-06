package com.delta.oms.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateShipmentRequest {

    @NotNull(message = "Order ID is required")
    private Long orderId;

    @Size(max = 100, message = "Tracking number must not exceed 100 characters")
    private String trackingNumber;

    @Size(max = 50, message = "Carrier must not exceed 50 characters")
    private String carrier;

    @Size(max = 1000, message = "Note must not exceed 1000 characters")
    private String note;

    private LocalDateTime estimatedDelivery;
}
