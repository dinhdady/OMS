package com.delta.oms.dto;

import com.delta.oms.common.enums.VariantStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductVariantUpdateDto {
    
    @Size(max = 100, message = "Variant name must not exceed 100 characters")
    private String variantName;

    @Size(max = 50, message = "SKU must not exceed 50 characters")
    private String sku;

    @DecimalMin(value = "0.01", message = "Selling price must be greater than 0")
    private BigDecimal sellingPrice;

    @Min(value = 0, message = "Stock quantity cannot be negative")
    private Integer stockQuantity;

    @Min(value = 0, message = "Low stock threshold cannot be negative")
    private Integer lowStockThreshold;

    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    private String imageUrl;

    private VariantStatus status;
}
