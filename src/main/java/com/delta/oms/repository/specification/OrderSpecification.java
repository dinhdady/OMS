package com.delta.oms.repository.specification;

import com.delta.oms.entity.Order;
import com.delta.oms.entity.enums.OrderStatus;
import com.delta.oms.entity.enums.PaymentStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Specification class for flexible Order querying
 * Uses JPA Criteria API for dynamic query building
 * Supports complex filtering with multiple criteria
 */
@Component
public class OrderSpecification {

    /**
     * Creates specification for keyword search
     * Searches in orderCode, customerName, customerEmail
     * 
     * @param keyword Search term
     * @return Specification for keyword filtering
     */
    public static Specification<Order> hasKeyword(String keyword) {
        return (root, query, criteriaBuilder) -> {
            if (keyword == null || keyword.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            String searchPattern = "%" + keyword.toLowerCase() + "%";
            
            Predicate orderCodeMatch = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("orderCode")), searchPattern);
            
            Predicate customerNameMatch = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("customer").get("fullName")), searchPattern);
            
            Predicate customerEmailMatch = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("customer").get("email")), searchPattern);

            return criteriaBuilder.or(orderCodeMatch, customerNameMatch, customerEmailMatch);
        };
    }

    /**
     * Creates specification for order status filtering
     * 
     * @param status Order status to filter
     * @return Specification for status filtering
     */
    public static Specification<Order> hasStatus(OrderStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    /**
     * Creates specification for payment status filtering
     * 
     * @param paymentStatus Payment status to filter
     * @return Specification for payment status filtering
     */
    public static Specification<Order> hasPaymentStatus(PaymentStatus paymentStatus) {
        return (root, query, criteriaBuilder) -> {
            if (paymentStatus == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("paymentStatus"), paymentStatus);
        };
    }

    /**
     * Creates specification for customer filtering
     * 
     * @param customerId Customer ID to filter
     * @return Specification for customer filtering
     */
    public static Specification<Order> hasCustomer(Long customerId) {
        return (root, query, criteriaBuilder) -> {
            if (customerId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("customer").get("id"), customerId);
        };
    }

    /**
     * Creates specification for assigned staff filtering
     * 
     * @param staffId Staff ID to filter
     * @return Specification for staff filtering
     */
    public static Specification<Order> hasAssignedStaff(Long staffId) {
        return (root, query, criteriaBuilder) -> {
            if (staffId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("assignedStaff").get("id"), staffId);
        };
    }

    /**
     * Creates specification for date range filtering
     * Filters orders created between the given dates
     * 
     * @param fromDate Start date (inclusive)
     * @param toDate End date (inclusive)
     * @return Specification for date range filtering
     */
    public static Specification<Order> createdBetween(LocalDateTime fromDate, LocalDateTime toDate) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (fromDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                    root.get("createdAt"), fromDate));
            }

            if (toDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                    root.get("createdAt"), toDate));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Creates specification for total amount range filtering
     * Filters orders with total amount within the given range
     * 
     * @param minAmount Minimum amount (inclusive)
     * @param maxAmount Maximum amount (inclusive)
     * @return Specification for amount range filtering
     */
    public static Specification<Order> totalAmountBetween(BigDecimal minAmount, BigDecimal maxAmount) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (minAmount != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                    root.get("totalAmount"), minAmount));
            }

            if (maxAmount != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                    root.get("totalAmount"), maxAmount));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Creates specification for overdue orders
     * Orders that are not fully paid and created more than specified days ago
     * 
     * @param overdueDays Number of days to consider as overdue
     * @return Specification for overdue orders
     */
    public static Specification<Order> isOverdue(int overdueDays) {
        return (root, query, criteriaBuilder) -> {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(overdueDays);
            
            Predicate createdBefore = criteriaBuilder.lessThan(root.get("createdAt"), cutoffDate);
            Predicate notFullyPaid = criteriaBuilder.lessThan(
                root.get("paidAmount"), root.get("totalAmount"));
            Predicate notCancelled = criteriaBuilder.notEqual(root.get("status"), OrderStatus.CANCELLED);
            
            return criteriaBuilder.and(createdBefore, notFullyPaid, notCancelled);
        };
    }

    /**
     * Creates specification for orders with debt
     * Orders where paid amount is less than total amount
     * 
     * @return Specification for orders with debt
     */
    public static Specification<Order> hasDebt() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.lessThan(root.get("paidAmount"), root.get("totalAmount"));
    }

    /**
     * Creates specification for fully paid orders
     * Orders where paid amount is equal to or greater than total amount
     * 
     * @return Specification for fully paid orders
     */
    public static Specification<Order> isFullyPaid() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.greaterThanOrEqualTo(root.get("paidAmount"), root.get("totalAmount"));
    }

    /**
     * Creates specification for orders with specific items
     * Filters orders that contain specific product variants
     * 
     * @param productVariantId Product variant ID to search for
     * @return Specification for orders with specific items
     */
    public static Specification<Order> hasProductVariant(Long productVariantId) {
        return (root, query, criteriaBuilder) -> {
            if (productVariantId == null) {
                return criteriaBuilder.conjunction();
            }
            
            // Join with orderItems and filter by productVariant
            root.join("orderItems");
            return criteriaBuilder.equal(
                root.get("orderItems").get("productVariant").get("id"), productVariantId);
        };
    }

    /**
     * Creates specification for orders without assigned staff
     * Orders that haven't been assigned to any staff member
     * 
     * @return Specification for unassigned orders
     */
    public static Specification<Order> hasNoAssignedStaff() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.isNull(root.get("assignedStaff"));
    }

    /**
     * Creates specification for recent orders
     * Orders created within the last specified number of days
     * 
     * @param days Number of days to look back
     * @return Specification for recent orders
     */
    public static Specification<Order> isRecent(int days) {
        return (root, query, criteriaBuilder) -> {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
            return criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), cutoffDate);
        };
    }

    /**
     * Creates specification for orders with high value
     * Orders with total amount above specified threshold
     * 
     * @param threshold Minimum amount to consider high value
     * @return Specification for high value orders
     */
    public static Specification<Order> isHighValue(BigDecimal threshold) {
        return (root, query, criteriaBuilder) -> {
            if (threshold == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.greaterThan(root.get("totalAmount"), threshold);
        };
    }

    /**
     * Creates specification for orders with specific order codes
     * Used for batch processing of specific orders
     * 
     * @param orderCodes List of order codes to filter
     * @return Specification for specific order codes
     */
    public static Specification<Order> hasOrderCodes(List<String> orderCodes) {
        return (root, query, criteriaBuilder) -> {
            if (orderCodes == null || orderCodes.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return root.get("orderCode").in(orderCodes);
        };
    }
}
