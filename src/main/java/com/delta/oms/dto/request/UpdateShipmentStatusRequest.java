package com.delta.oms.dto.request;

import com.delta.oms.entity.enums.ShipmentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateShipmentStatusRequest {

    @NotNull(message = "Shipment status is required")
    private ShipmentStatus status;

    @Size(max = 100, message = "Delivered by must not exceed 100 characters")
    private String deliveredBy;

    @Size(max = 1000, message = "Note must not exceed 1000 characters")
    private String note;
}
