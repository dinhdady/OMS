package com.delta.oms.entity;

import com.delta.oms.common.BaseEntity;
import com.delta.oms.entity.enums.ShipmentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "shipments")
@Getter
@Setter
public class Shipment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "tracking_number", length = 100)
    private String trackingNumber;

    @Column(length = 50)
    private String carrier;

    @Enumerated(EnumType.STRING)
    private ShipmentStatus status;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(name = "shipped_at")
    private LocalDateTime shippedAt;

    @Column(name = "estimated_delivery")
    private LocalDateTime estimatedDelivery;

    @Column(name = "actual_delivery")
    private LocalDateTime actualDelivery;

    @Column(name = "delivered_by", length = 100)
    private String deliveredBy;

    // BaseEntity đã có: createdAt, createdBy, updatedAt, updatedBy, deleted, deletedAt, deletedBy

    // Thêm constructor mặc định
    public Shipment() {}

    // Thêm builder pattern nếu cần
    public static ShipmentBuilder builder() {
        return new ShipmentBuilder();
    }

    public static class ShipmentBuilder {
        private Shipment shipment = new Shipment();

        public ShipmentBuilder order(Order order) {
            shipment.setOrder(order);
            return this;
        }

        public ShipmentBuilder trackingNumber(String trackingNumber) {
            shipment.setTrackingNumber(trackingNumber);
            return this;
        }

        public ShipmentBuilder carrier(String carrier) {
            shipment.setCarrier(carrier);
            return this;
        }

        public ShipmentBuilder status(ShipmentStatus status) {
            shipment.setStatus(status);
            return this;
        }

        public ShipmentBuilder note(String note) {
            shipment.setNote(note);
            return this;
        }

        public ShipmentBuilder shippedAt(LocalDateTime shippedAt) {
            shipment.setShippedAt(shippedAt);
            return this;
        }

        public ShipmentBuilder estimatedDelivery(LocalDateTime estimatedDelivery) {
            shipment.setEstimatedDelivery(estimatedDelivery);
            return this;
        }

        public ShipmentBuilder actualDelivery(LocalDateTime actualDelivery) {
            shipment.setActualDelivery(actualDelivery);
            return this;
        }

        public ShipmentBuilder deliveredBy(String deliveredBy) {
            shipment.setDeliveredBy(deliveredBy);
            return this;
        }

        public Shipment build() {
            return shipment;
        }
    }
}