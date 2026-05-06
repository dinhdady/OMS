package com.delta.oms.entity;

import com.delta.oms.common.BaseEntity;
import com.delta.oms.entity.enums.OrderStatus;
import com.delta.oms.entity.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders", indexes = {
        @Index(name = "idx_order_code", columnList = "order_code"),
        @Index(name = "idx_customer_id", columnList = "customer_id"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_created_at", columnList = "created_at"),
        @Index(name = "idx_assigned_staff", columnList = "assigned_staff_id")
})
@Getter
@Setter
public class Order extends BaseEntity {

    @Column(nullable = false, unique = true, length = 50)
    private String orderCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_order_customer"))
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_staff_id", foreignKey = @ForeignKey(name = "fk_order_staff"))
    private User assignedStaff;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 12, scale = 2, columnDefinition = "DECIMAL(12,2) DEFAULT 0")
    private BigDecimal taxAmount;

    @Column(nullable = false, precision = 12, scale = 2, columnDefinition = "DECIMAL(12,2) DEFAULT 0")
    private BigDecimal shippingCost;

    @Column(nullable = false, precision = 12, scale = 2, columnDefinition = "DECIMAL(12,2) DEFAULT 0")
    private BigDecimal discountAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    // Các field mới được sử dụng trong OrderServiceImpl
    @Column(precision = 12, scale = 2, columnDefinition = "DECIMAL(12,2) DEFAULT 0")
    private BigDecimal shippingFee;

    @Column(precision = 5, scale = 2, columnDefinition = "DECIMAL(5,2) DEFAULT 0")
    private BigDecimal discountPercent;

    @Column(name = "shipping_address_snapshot", columnDefinition = "TEXT")
    private String shippingAddressSnapshot;

    @Column(length = 500)
    private String billingAddress;

    @Column(name = "internal_note", length = 500)
    private String internalNote;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(name = "paid_amount", precision = 12, scale = 2, columnDefinition = "DECIMAL(12,2) DEFAULT 0")
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Column(name = "debt_amount", precision = 12, scale = 2)
    private BigDecimal debtAmount;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancelled_by", length = 100)
    private String cancelledBy;

    @Column(name = "cancel_reason", length = 255)
    private String cancelReason;

    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Payment> payments = new ArrayList<>();

    @OneToOne(mappedBy = "order", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Shipment shipment;

    // Helper method để tương thích với code cũ
    @Transient
    public List<OrderItem> getItems() {
        return orderItems;
    }

    @Transient
    public void setItems(List<OrderItem> items) {
        this.orderItems = items;
    }

    @PrePersist
    protected void onCreate() {
        if (status == null) {
            status = OrderStatus.DRAFT;
        }
        if (paymentStatus == null) {
            paymentStatus = PaymentStatus.UNPAID;
        }
        if (subtotal == null) {
            subtotal = BigDecimal.ZERO;
        }
        if (taxAmount == null) {
            taxAmount = BigDecimal.ZERO;
        }
        if (shippingCost == null) {
            shippingCost = BigDecimal.ZERO;
        }
        if (discountAmount == null) {
            discountAmount = BigDecimal.ZERO;
        }
        if (totalAmount == null) {
            totalAmount = BigDecimal.ZERO;
        }
        if (paidAmount == null) {
            paidAmount = BigDecimal.ZERO;
        }
        if (shippingFee == null) {
            shippingFee = BigDecimal.ZERO;
        }
        if (discountPercent == null) {
            discountPercent = BigDecimal.ZERO;
        }
        if (debtAmount == null) {
            debtAmount = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        calculateDebtAmount();
    }

    public void calculateTotals() {
        if (orderItems != null && !orderItems.isEmpty()) {
            subtotal = orderItems.stream()
                    .map(OrderItem::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        } else if (subtotal == null) {
            subtotal = BigDecimal.ZERO;
        }

        // Tính toán discountAmount từ discountPercent nếu cần
        BigDecimal appliedDiscount = discountAmount;
        if (discountPercent != null && discountPercent.compareTo(BigDecimal.ZERO) > 0 && subtotal != null) {
            appliedDiscount = subtotal.multiply(discountPercent).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
        }

        // Tính totalAmount
        totalAmount = subtotal
                .add(taxAmount != null ? taxAmount : BigDecimal.ZERO)
                .add(shippingCost != null ? shippingCost : BigDecimal.ZERO)
                .add(shippingFee != null ? shippingFee : BigDecimal.ZERO)
                .subtract(appliedDiscount != null ? appliedDiscount : discountAmount != null ? discountAmount : BigDecimal.ZERO);

        // Đảm bảo totalAmount không âm
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            totalAmount = BigDecimal.ZERO;
        }

        calculateDebtAmount();
    }

    private void calculateDebtAmount() {
        if (totalAmount != null && paidAmount != null) {
            debtAmount = totalAmount.subtract(paidAmount);
            if (debtAmount.compareTo(BigDecimal.ZERO) < 0) {
                debtAmount = BigDecimal.ZERO;
            }
        }
    }

    // Helper method để cập nhật payment status dựa trên paidAmount và totalAmount
    public void updatePaymentStatus() {
        if (paidAmount == null || totalAmount == null) {
            paymentStatus = PaymentStatus.UNPAID;
            return;
        }

        if (paidAmount.compareTo(BigDecimal.ZERO) == 0) {
            paymentStatus = PaymentStatus.UNPAID;
        } else if (paidAmount.compareTo(totalAmount) < 0) {
            paymentStatus = PaymentStatus.PARTIAL;
        } else {
            paymentStatus = PaymentStatus.PAID;
        }
    }
}