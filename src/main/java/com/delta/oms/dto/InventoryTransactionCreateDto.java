package com.delta.oms.dto;

import com.delta.oms.common.enums.TransactionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class InventoryTransactionCreateDto {
    
    @NotNull(message = "Product variant ID is required")
    private Long productVariantId;

    @NotNull(message = "Transaction type is required")
    private TransactionType type;

    @NotNull(message = "Quantity is required")
    private Integer quantity;

    @Size(max = 50, message = "Reference type must not exceed 50 characters")
    private String referenceType;

    private Long referenceId;

    @Size(max = 255, message = "Note must not exceed 255 characters")
    private String note;
}
