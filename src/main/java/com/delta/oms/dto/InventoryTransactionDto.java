package com.delta.oms.dto;

import com.delta.oms.common.enums.TransactionType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InventoryTransactionDto {
    private Long id;
    private Long productVariantId;
    private String productVariantSku;
    private String productVariantName;
    private String productName;
    private TransactionType type;
    private Integer quantity;
    private Integer quantityBefore;
    private Integer quantityAfter;
    private String referenceType;
    private Long referenceId;
    private String referenceDisplay;
    private String note;
    private String createdBy;
    private LocalDateTime createdAt;
}
