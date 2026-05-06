package com.delta.oms.repository;

import com.delta.oms.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    List<Payment> findByOrderId(Long orderId);
    
    @Query("SELECT p FROM Payment p WHERE p.order.id = :orderId ORDER BY p.createdAt DESC")
    List<Payment> findByOrderIdOrderByCreatedAtDesc(@Param("orderId") Long orderId);
    
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.order.id = :orderId")
    long countByOrderId(@Param("orderId") Long orderId);
    
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.order.id = :orderId AND p.paymentStatus = 'SUCCESS'")
    java.math.BigDecimal sumSuccessfulPaymentsByOrderId(@Param("orderId") Long orderId);
}
