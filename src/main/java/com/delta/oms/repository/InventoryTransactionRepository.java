package com.delta.oms.repository;

import com.delta.oms.entity.InventoryTransaction;
import com.delta.oms.common.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {

    @Query("SELECT it FROM InventoryTransaction it WHERE it.productVariant.id = :variantId ORDER BY it.createdAt DESC")
    List<InventoryTransaction> findByVariantOrderByCreatedAtDesc(@Param("variantId") Long variantId);

    @Query("SELECT it FROM InventoryTransaction it WHERE it.productVariant.id = :variantId AND it.type = :type ORDER BY it.createdAt DESC")
    List<InventoryTransaction> findByVariantAndType(@Param("variantId") Long variantId, @Param("type") TransactionType type);

    @Query("SELECT it FROM InventoryTransaction it WHERE it.productVariant.id = :variantId AND it.createdAt >= :since ORDER BY it.createdAt DESC")
    List<InventoryTransaction> findByVariantSince(@Param("variantId") Long variantId, @Param("since") LocalDateTime since);

    @Query("SELECT it FROM InventoryTransaction it WHERE it.type = :type ORDER BY it.createdAt DESC")
    Page<InventoryTransaction> findByType(@Param("type") TransactionType type, Pageable pageable);

    @Query("SELECT it FROM InventoryTransaction it WHERE it.referenceType = :referenceType AND it.referenceId = :referenceId ORDER BY it.createdAt DESC")
    List<InventoryTransaction> findByReference(@Param("referenceType") String referenceType, @Param("referenceId") Long referenceId);

    @Query("SELECT it FROM InventoryTransaction it WHERE it.createdBy = :username ORDER BY it.createdAt DESC")
    Page<InventoryTransaction> findByCreatedBy(@Param("username") String username, Pageable pageable);

    @Query("SELECT it FROM InventoryTransaction it WHERE it.createdAt BETWEEN :startDate AND :endDate ORDER BY it.createdAt DESC")
    List<InventoryTransaction> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(it) FROM InventoryTransaction it WHERE it.productVariant.id = :variantId AND it.type = :type AND it.createdAt >= :since")
    long countByVariantAndTypeSince(@Param("variantId") Long variantId, @Param("type") TransactionType type, @Param("since") LocalDateTime since);

    @Query("SELECT SUM(it.quantity) FROM InventoryTransaction it WHERE it.productVariant.id = :variantId AND it.type = :type AND it.createdAt >= :since")
    Integer sumQuantityByVariantAndTypeSince(@Param("variantId") Long variantId, @Param("type") TransactionType type, @Param("since") LocalDateTime since);

    @Query("SELECT it FROM InventoryTransaction it WHERE " +
           "(:variantId IS NULL OR it.productVariant.id = :variantId) AND " +
           "(:type IS NULL OR it.type = :type) AND " +
           "(:createdBy IS NULL OR it.createdBy = :createdBy) AND " +
           "(:startDate IS NULL OR it.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR it.createdAt <= :endDate) " +
           "ORDER BY it.createdAt DESC")
    Page<InventoryTransaction> searchWithFilters(
            @Param("variantId") Long variantId,
            @Param("type") TransactionType type,
            @Param("createdBy") String createdBy,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    @Query("SELECT it FROM InventoryTransaction it WHERE it.quantityBefore != it.quantityAfter AND it.type != 'ADJUSTMENT' ORDER BY it.createdAt DESC")
    List<InventoryTransaction> findUnexpectedStockChanges();
}
