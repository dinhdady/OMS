package com.delta.oms.dto.response;

import lombok.Data;

@Data
public class ShippingAddressSnapshotResponse {
    private String recipientName;
    private String phone;
    private String province;
    private String district;
    private String ward;
    private String streetAddress;
    private String fullAddress;
}
