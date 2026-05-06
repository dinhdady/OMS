package com.delta.oms.dto.response;

import com.delta.oms.entity.enums.ShipmentStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShipmentResponse {
    private Long id;
    private Long orderId;
    private String trackingNumber;
    private String carrier;
    private ShipmentStatus status;
    private String note;
    private LocalDateTime shippedAt;
    private LocalDateTime estimatedDelivery;
    private LocalDateTime actualDelivery;
    private String deliveredBy;
    private LocalDateTime createdAt;
    private String createdBy;
}
