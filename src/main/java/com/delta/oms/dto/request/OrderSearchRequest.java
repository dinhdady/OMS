package com.delta.oms.dto.request;

import com.delta.oms.entity.enums.OrderStatus;
import com.delta.oms.entity.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Getter
@Setter
@Builder
public class OrderSearchRequest {

    private String keyword;

    private OrderStatus status;

    private PaymentStatus paymentStatus;

    private Long customerId;

    private Long assignedStaffId;

    private LocalDateTime fromDate;

    private LocalDateTime toDate;

    private BigDecimal minAmount;

    private BigDecimal maxAmount;

    @Builder.Default
    private int page = 0;

    @Builder.Default
    private int size = 10;

    @Builder.Default
    private String sortBy = "createdAt";

    @Builder.Default
    private String sortDir = "desc";
}