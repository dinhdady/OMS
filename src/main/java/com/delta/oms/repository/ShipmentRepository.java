package com.delta.oms.repository;

import com.delta.oms.entity.Shipment;
import com.delta.oms.entity.enums.ShipmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    Optional<Shipment> findByOrderId(Long orderId);

    Optional<Shipment> findByTrackingNumber(String trackingNumber);

    List<Shipment> findByStatus(ShipmentStatus status);

    // SỬA method này - carrier là String, không có .name
    // Cách 1: Tìm theo carrier trực tiếp
    List<Shipment> findByCarrier(String carrier);

    // Cách 2: Nếu muốn tìm theo tên carrier chứa keyword
    List<Shipment> findByCarrierContaining(String carrier);

    // Hoặc xóa method findByCarrierName và thay bằng:
    @Query("SELECT s FROM Shipment s WHERE s.carrier = :carrier")
    List<Shipment> findByCarrierName(@Param("carrier") String carrier);

    @Query("SELECT s FROM Shipment s WHERE s.order.id = :orderId")
    Optional<Shipment> findByOrderIdWithDetails(@Param("orderId") Long orderId);

    @Query("SELECT s FROM Shipment s WHERE s.status = :status AND s.shippedAt IS NOT NULL")
    List<Shipment> findByStatusShipped(@Param("status") ShipmentStatus status);

    @Query("SELECT s FROM Shipment s WHERE s.estimatedDelivery BETWEEN :startDate AND :endDate")
    List<Shipment> findByEstimatedDeliveryBetween(@Param("startDate") LocalDateTime startDate,
                                                  @Param("endDate") LocalDateTime endDate);

    @Query("SELECT s FROM Shipment s WHERE s.status = :status AND s.actualDelivery IS NULL AND s.estimatedDelivery < :now")
    List<Shipment> findOverdueShipments(@Param("status") ShipmentStatus status,
                                        @Param("now") LocalDateTime now);

    @Modifying
    @Transactional
    @Query("UPDATE Shipment s SET s.status = :status, s.actualDelivery = :deliveryTime, s.deliveredBy = :deliveredBy WHERE s.id = :id")
    int updateDeliveryStatus(@Param("id") Long id,
                             @Param("status") ShipmentStatus status,
                             @Param("deliveryTime") LocalDateTime deliveryTime,
                             @Param("deliveredBy") String deliveredBy);

    @Modifying
    @Transactional
    @Query("UPDATE Shipment s SET s.trackingNumber = :trackingNumber, s.carrier = :carrier, s.shippedAt = :shippedAt WHERE s.id = :id")
    int updateShippingInfo(@Param("id") Long id,
                           @Param("trackingNumber") String trackingNumber,
                           @Param("carrier") String carrier,
                           @Param("shippedAt") LocalDateTime shippedAt);

    @Query("SELECT COUNT(s) FROM Shipment s WHERE s.status = :status")
    long countByStatus(@Param("status") ShipmentStatus status);

    Page<Shipment> findByOrderCustomerId(Long customerId, Pageable pageable);

    List<Shipment> findByShippedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
}