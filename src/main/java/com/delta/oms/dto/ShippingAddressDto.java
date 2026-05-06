package com.delta.oms.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShippingAddressDto {
    private Long id;
    private Long customerId;
    private String label;
    private String recipientName;
    private String phone;
    private String province;
    private String district;
    private String ward;
    private String streetAddress;
    private Boolean isDefault;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
