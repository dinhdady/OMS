package com.delta.oms.service.helper;

import com.delta.oms.common.exception.BusinessException;
import com.delta.oms.entity.enums.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * State machine for managing order status transitions
 * Ensures order lifecycle integrity and prevents invalid status changes
 * Follows finite state machine pattern for order management
 */
@Component
@Slf4j
public class OrderStateMachine {

    // Define valid transitions for each order status
    private final Map<OrderStatus, Set<OrderStatus>> validTransitions = new ConcurrentHashMap<>();

    public OrderStateMachine() {
        initializeTransitions();
    }

    /**
     * Initializes all valid order status transitions
     * This defines the complete order lifecycle
     */
    private void initializeTransitions() {
        // DRAFT can move to PENDING or CANCELLED
        validTransitions.put(OrderStatus.DRAFT, EnumSet.of(
                OrderStatus.PENDING, 
                OrderStatus.CANCELLED
        ));

        // PENDING can move to CONFIRMED or CANCELLED
        validTransitions.put(OrderStatus.PENDING, EnumSet.of(
                OrderStatus.CONFIRMED, 
                OrderStatus.CANCELLED
        ));

        // CONFIRMED can move to PROCESSING, SHIPPING, or CANCELLED
        validTransitions.put(OrderStatus.CONFIRMED, EnumSet.of(
                OrderStatus.PROCESSING, 
                OrderStatus.SHIPPING, 
                OrderStatus.CANCELLED
        ));

        // PROCESSING can move to SHIPPING or CANCELLED
        validTransitions.put(OrderStatus.PROCESSING, EnumSet.of(
                OrderStatus.SHIPPING, 
                OrderStatus.CANCELLED
        ));

        // SHIPPING can move to DELIVERED or CANCELLED
        validTransitions.put(OrderStatus.SHIPPING, EnumSet.of(
                OrderStatus.DELIVERED, 
                OrderStatus.CANCELLED
        ));

        // DELIVERED can only move to RETURNED
        validTransitions.put(OrderStatus.DELIVERED, EnumSet.of(
                OrderStatus.RETURNED
        ));

        // CANCELLED and RETURNED are terminal states
        validTransitions.put(OrderStatus.CANCELLED, EnumSet.noneOf(OrderStatus.class));
        validTransitions.put(OrderStatus.RETURNED, EnumSet.noneOf(OrderStatus.class));
    }

    /**
     * Validates if a status transition is allowed
     * Throws BusinessException if transition is invalid
     * 
     * @param currentStatus Current order status
     * @param newStatus Desired new status
     * @throws BusinessException if transition is not allowed
     */
    public void validateTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        if (currentStatus == null) {
            throw new BusinessException("Current status cannot be null");
        }

        if (newStatus == null) {
            throw new BusinessException("New status cannot be null");
        }

        // If status is the same, no transition needed
        if (currentStatus == newStatus) {
            log.debug("No status change needed: {} -> {}", currentStatus, newStatus);
            return;
        }

        Set<OrderStatus> allowedTransitions = validTransitions.get(currentStatus);
        
        if (allowedTransitions == null || !allowedTransitions.contains(newStatus)) {
            String errorMessage = String.format(
                "Invalid order status transition from %s to %s. Allowed transitions: %s",
                currentStatus, newStatus, allowedTransitions
            );
            log.error("Invalid status transition: {}", errorMessage);
            throw new BusinessException(errorMessage);
        }

        log.debug("Valid status transition: {} -> {}", currentStatus, newStatus);
    }

    /**
     * Checks if a transition is valid without throwing exception
     * Used for conditional logic and UI validation
     * 
     * @param currentStatus Current order status
     * @param newStatus Desired new status
     * @return true if transition is valid, false otherwise
     */
    public boolean isValidTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        try {
            validateTransition(currentStatus, newStatus);
            return true;
        } catch (BusinessException e) {
            return false;
        }
    }

    /**
     * Gets all possible next statuses for a given current status
     * Used for UI dropdown options and API documentation
     * 
     * @param currentStatus Current order status
     * @return Set of allowed next statuses
     */
    public Set<OrderStatus> getAllowedTransitions(OrderStatus currentStatus) {
        if (currentStatus == null) {
            return EnumSet.noneOf(OrderStatus.class);
        }
        
        Set<OrderStatus> transitions = validTransitions.get(currentStatus);
        return transitions != null ? transitions : EnumSet.noneOf(OrderStatus.class);
    }

    /**
     * Checks if an order is in a terminal state
     * Terminal states cannot be changed further
     * 
     * @param status Order status to check
     * @return true if status is terminal, false otherwise
     */
    public boolean isTerminalState(OrderStatus status) {
        if (status == null) {
            return false;
        }
        
        Set<OrderStatus> transitions = validTransitions.get(status);
        return transitions == null || transitions.isEmpty();
    }

    /**
     * Checks if an order can be cancelled
     * Orders that are delivered or already cancelled cannot be cancelled again
     * 
     * @param status Current order status
     * @return true if order can be cancelled, false otherwise
     */
    public boolean canCancel(OrderStatus status) {
        return isValidTransition(status, OrderStatus.CANCELLED);
    }

    /**
     * Checks if an order can be returned
     * Only delivered orders can be returned
     * 
     * @param status Current order status
     * @return true if order can be returned, false otherwise
     */
    public boolean canReturn(OrderStatus status) {
        return isValidTransition(status, OrderStatus.RETURNED);
    }

    /**
     * Gets the order lifecycle flow from start to finish
     * Used for documentation and process visualization
     * 
     * @return Array of statuses in logical order
     */
    public OrderStatus[] getLifecycleFlow() {
        return new OrderStatus[] {
                OrderStatus.DRAFT,
                OrderStatus.PENDING,
                OrderStatus.CONFIRMED,
                OrderStatus.PROCESSING,
                OrderStatus.SHIPPING,
                OrderStatus.DELIVERED,
                OrderStatus.RETURNED,
                OrderStatus.CANCELLED
        };
    }

    /**
     * Gets user-friendly description of status transition
     * Used for audit logs and notifications
     * 
     * @param currentStatus Current order status
     * @param newStatus New order status
     * @return Human-readable description of the transition
     */
    public String getTransitionDescription(OrderStatus currentStatus, OrderStatus newStatus) {
        if (currentStatus == newStatus) {
            return "No status change";
        }

        switch (newStatus) {
            case PENDING:
                return "Order submitted and pending confirmation";
            case CONFIRMED:
                return "Order confirmed and inventory reserved";
            case PROCESSING:
                return "Order being processed for shipment";
            case SHIPPING:
                return "Order shipped to customer";
            case DELIVERED:
                return "Order delivered successfully";
            case CANCELLED:
                return "Order cancelled";
            case RETURNED:
                return "Order returned by customer";
            default:
                return String.format("Order status changed from %s to %s", currentStatus, newStatus);
        }
    }
}
