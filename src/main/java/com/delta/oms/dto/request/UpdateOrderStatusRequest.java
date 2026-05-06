package com.delta.oms.dto.request;

import com.delta.oms.entity.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class UpdateOrderStatusRequest {
    
    @NotNull(message = "New status is required")
    private OrderStatus newStatus;
    
    private String note;
    
    // For cancellation
    private String cancelReason;
}
