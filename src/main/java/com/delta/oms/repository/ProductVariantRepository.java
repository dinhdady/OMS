package com.delta.oms.repository;

import com.delta.oms.entity.ProductVariant;
import com.delta.oms.common.enums.VariantStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    Optional<ProductVariant> findBySku(String sku);

    @Query("SELECT pv FROM ProductVariant pv WHERE pv.sku = :sku AND pv.deletedAt IS NULL")
    Optional<ProductVariant> findActiveBySku(@Param("sku") String sku);

    boolean existsBySku(String sku);

    @Query("SELECT pv FROM ProductVariant pv WHERE pv.id = :id AND pv.deletedAt IS NULL")
    Optional<ProductVariant> findActiveById(@Param("id") Long id);

    @Query(value = "SELECT pv FROM ProductVariant pv WHERE pv.deletedAt IS NULL",
           countQuery = "SELECT COUNT(pv) FROM ProductVariant pv WHERE pv.deletedAt IS NULL")
    Page<ProductVariant> findAllActive(Pageable pageable);

    @Query("SELECT pv FROM ProductVariant pv WHERE pv.product.id = :productId AND pv.deletedAt IS NULL")
    List<ProductVariant> findActiveByProduct(@Param("productId") Long productId);

    @Query("SELECT pv FROM ProductVariant pv WHERE pv.product.id = :productId AND pv.status = :status AND pv.deletedAt IS NULL")
    List<ProductVariant> findByProductAndStatus(@Param("productId") Long productId, @Param("status") VariantStatus status);

    @Query("SELECT pv FROM ProductVariant pv WHERE pv.stockQuantity <= pv.lowStockThreshold AND pv.status = 'ACTIVE' AND pv.deletedAt IS NULL")
    List<ProductVariant> findLowStockVariants();

    @Query("SELECT pv FROM ProductVariant pv WHERE pv.stockQuantity = 0 AND pv.status = 'ACTIVE' AND pv.deletedAt IS NULL")
    List<ProductVariant> findOutOfStockVariants();

    @Query("SELECT pv FROM ProductVariant pv WHERE pv.deletedAt IS NULL AND " +
           "(LOWER(pv.variantName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(pv.sku) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<ProductVariant> searchActiveVariants(@Param("search") String search, Pageable pageable);

    @Query("SELECT pv FROM ProductVariant pv WHERE pv.product.id = :productId AND pv.deletedAt IS NULL AND " +
           "(LOWER(pv.variantName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(pv.sku) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<ProductVariant> searchByProduct(@Param("productId") Long productId, @Param("search") String search);

    @Query("SELECT COUNT(pv) FROM ProductVariant pv WHERE pv.product.id = :productId AND pv.deletedAt IS NULL")
    long countActiveByProduct(@Param("productId") Long productId);

    @Query("SELECT SUM(pv.stockQuantity) FROM ProductVariant pv WHERE pv.product.id = :productId AND pv.status = 'ACTIVE' AND pv.deletedAt IS NULL")
    Integer sumStockByProduct(@Param("productId") Long productId);

    @Query("SELECT pv FROM ProductVariant pv WHERE pv.deletedAt IS NULL ORDER BY pv.createdAt DESC")
    List<ProductVariant> findAllActiveOrderByCreatedAtDesc();

    @Query("SELECT pv FROM ProductVariant pv WHERE pv.product.id = :productId AND pv.deletedAt IS NULL ORDER BY pv.createdAt DESC")
    List<ProductVariant> findByProductOrderByCreatedAtDesc(@Param("productId") Long productId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT pv FROM ProductVariant pv WHERE pv.id = :id")
    Optional<ProductVariant> findByIdWithLock(@Param("id") Long id);

}
