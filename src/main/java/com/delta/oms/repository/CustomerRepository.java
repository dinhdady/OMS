package com.delta.oms.repository;

import com.delta.oms.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    @Query("SELECT c FROM Customer c WHERE c.deletedAt IS NULL")
    List<Customer> findAllActive();

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.deletedAt IS NULL")
    long countActive();

    @Query("SELECT c FROM Customer c WHERE c.id = :id AND c.deletedAt IS NULL")
    Optional<Customer> findActiveById(@Param("id") Long id);

    boolean existsByEmailAndDeletedAtIsNull(String email);

    boolean existsByPhoneAndDeletedAtIsNull(String phone);

    @Query("SELECT c FROM Customer c WHERE c.deletedAt IS NULL AND (" +
            "LOWER(c.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
            "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
            "LOWER(c.phone) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
            "LOWER(c.email) LIKE LOWER(CONCAT('%', :name, '%')))")
    List<Customer> searchByNameOrPhone(@Param("name") String name);
}
