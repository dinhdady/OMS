package com.delta.oms.dto;

import com.delta.oms.common.enums.VariantStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductVariantDto {
    private Long id;
    private Long productId;
    private String productName;
    private String productSku;
    private String variantName;
    private String sku;
    private BigDecimal sellingPrice;
    private Integer stockQuantity;
    private Integer lowStockThreshold;
    private String imageUrl;
    private VariantStatus status;
    private Boolean isLowStock;
    private Boolean isOutOfStock;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
