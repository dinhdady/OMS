package com.delta.oms.repository;

import com.delta.oms.entity.Order;
import com.delta.oms.entity.enums.OrderStatus;
import com.delta.oms.entity.enums.PaymentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerId(Long customerId);

    List<Order> findByAssignedStaffId(Long staffId);

    List<Order> findByStatus(OrderStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Order o WHERE o.id = :id")
    Optional<Order> findByIdWithLock(@Param("id") Long id);

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = :status")
    BigDecimal sumTotalAmountByStatus(@Param("status") OrderStatus status);

    @Query("SELECT AVG(o.totalAmount) FROM Order o WHERE o.status = 'DELIVERED'")
    BigDecimal averageOrderValue();

    @Query("SELECT DISTINCT o FROM Order o " +
            "LEFT JOIN FETCH o.customer c " +
            "WHERE o.id = :id")
    Optional<Order> findByIdWithItems(@Param("id") Long id);

    @Query("SELECT o FROM Order o " +
            "LEFT JOIN o.customer c " +
            "WHERE " +
            "(:keyword IS NULL OR :keyword = '' OR " +
            "   LOWER(o.orderCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "   LOWER(CONCAT(c.firstName, ' ', c.lastName)) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "   LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:status IS NULL OR o.status = :status) " +
            "AND (:paymentStatus IS NULL OR o.paymentStatus = :paymentStatus) " +
            "AND (:customerId IS NULL OR o.customer.id = :customerId) " +
            "AND (:assignedStaffId IS NULL OR o.assignedStaff.id = :assignedStaffId) " +
            "AND (:fromDate IS NULL OR o.createdAt >= :fromDate) " +
            "AND (:toDate IS NULL OR o.createdAt <= :toDate) " +
            "AND (:minAmount IS NULL OR o.totalAmount >= :minAmount) " +
            "AND (:maxAmount IS NULL OR o.totalAmount <= :maxAmount)")
    Page<Order> searchOrders(@Param("keyword") String keyword,
                             @Param("status") OrderStatus status,
                             @Param("paymentStatus") PaymentStatus paymentStatus,
                             @Param("customerId") Long customerId,
                             @Param("assignedStaffId") Long assignedStaffId,
                             @Param("fromDate") LocalDateTime fromDate,
                             @Param("toDate") LocalDateTime toDate,
                             @Param("minAmount") BigDecimal minAmount,
                             @Param("maxAmount") BigDecimal maxAmount,
                             Pageable pageable);

    // ==================== Methods for OrderCodeGenerator ====================

    @Query(value = "SELECT MAX(CAST(SUBSTRING(order_code, 10, 4) AS UNSIGNED)) " +
            "FROM orders " +
            "WHERE order_code LIKE CONCAT('ORD-', :year, '-%')",
            nativeQuery = true)
    Integer findMaxSequenceByYear(@Param("year") String year);
}