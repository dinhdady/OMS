package com.delta.oms.repository;

import com.delta.oms.entity.ShippingAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShippingAddressRepository extends JpaRepository<ShippingAddress, Long> {

    @Query("SELECT sa FROM ShippingAddress sa WHERE sa.id = :id AND sa.deletedAt IS NULL")
    Optional<ShippingAddress> findActiveById(@Param("id") Long id);

    @Query("SELECT sa FROM ShippingAddress sa WHERE sa.customer.id = :customerId AND sa.deletedAt IS NULL")
    List<ShippingAddress> findActiveByCustomer(@Param("customerId") Long customerId);

    @Query("SELECT sa FROM ShippingAddress sa WHERE sa.customer.id = :customerId AND sa.isDefault = true AND sa.deletedAt IS NULL")
    Optional<ShippingAddress> findDefaultByCustomer(@Param("customerId") Long customerId);

    @Query("SELECT sa FROM ShippingAddress sa WHERE sa.customer.id = :customerId AND sa.deletedAt IS NULL ORDER BY sa.isDefault DESC, sa.createdAt ASC")
    List<ShippingAddress> findByCustomerOrderByDefault(@Param("customerId") Long customerId);

    @Query("SELECT COUNT(sa) FROM ShippingAddress sa WHERE sa.customer.id = :customerId AND sa.deletedAt IS NULL")
    long countActiveByCustomer(@Param("customerId") Long customerId);

    @Query("SELECT sa FROM ShippingAddress sa WHERE sa.customer.id = :customerId AND sa.deletedAt IS NULL AND " +
           "(LOWER(sa.recipientName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(sa.phone) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(sa.province) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(sa.district) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(sa.streetAddress) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<ShippingAddress> searchByCustomer(@Param("customerId") Long customerId, @Param("search") String search);

    boolean existsByCustomerIdAndRecipientNameAndPhoneAndDeletedAtIsNull(Long customerId, String recipientName, String phone);

    @Modifying
    @Query("UPDATE ShippingAddress sa SET sa.isDefault = false WHERE sa.customer.id = :customerId AND sa.id != :excludeId AND sa.deletedAt IS NULL")
    void unsetDefaultForOtherAddresses(@Param("customerId") Long customerId, @Param("excludeId") Long excludeId);
}
