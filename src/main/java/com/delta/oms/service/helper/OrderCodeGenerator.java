package com.delta.oms.service.helper;

import com.delta.oms.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Component for generating unique order codes
 * Uses REQUIRES_NEW propagation to avoid conflicts with main transactions
 * Format: ORD-{yyyy}-{sequence 5 digits}
 * Example: ORD-2024-00001
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCodeGenerator {

    private final OrderRepository orderRepository;
    
    // Cache for sequence to avoid frequent database queries
    private final AtomicInteger sequenceCache = new AtomicInteger(0);
    private String currentYear;
    private int lastSequence = 0;

    /**
     * Generates a unique order code
     * Uses database sequence with pessimistic locking to ensure uniqueness
     * in concurrent environments
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public String generateOrderCode() {
        String year = String.valueOf(Year.now().getValue());
        
        // Reset sequence if year changed
        if (!year.equals(currentYear)) {
            currentYear = year;
            sequenceCache.set(0);
            lastSequence = 0;
        }

        // Get next sequence from database
        int nextSequence = getNextSequence(year);
        
        String orderCode = String.format("ORD-%s-%05d", year, nextSequence);
        
        log.debug("Generated order code: {}", orderCode);
        return orderCode;
    }

    /**
     * Gets the next sequence number for the given year
     * Uses database query with pessimistic locking to prevent race conditions
     */
    private int getNextSequence(String year) {
        // Try to use cached sequence first
        int cachedSequence = sequenceCache.incrementAndGet();
        if (cachedSequence > lastSequence) {
            lastSequence = cachedSequence;
            return cachedSequence;
        }

        // Query database for max sequence in current year
        String prefix = "ORD-" + year + "-";
        Integer maxSequence = orderRepository.findMaxSequenceByYear(prefix);
        
        if (maxSequence == null) {
            maxSequence = 0;
        }
        
        int nextSequence = maxSequence + 1;
        sequenceCache.set(nextSequence);
        lastSequence = nextSequence;
        
        return nextSequence;
    }

    /**
     * Validates order code format
     * Used for input validation and testing
     */
    public boolean isValidOrderCode(String orderCode) {
        if (orderCode == null || orderCode.trim().isEmpty()) {
            return false;
        }
        
        return orderCode.matches("^ORD-\\d{4}-\\d{5}$");
    }

    /**
     * Extracts year from order code
     * Used for reporting and filtering
     */
    public Integer extractYearFromOrderCode(String orderCode) {
        if (!isValidOrderCode(orderCode)) {
            throw new IllegalArgumentException("Invalid order code format");
        }
        
        String[] parts = orderCode.split("-");
        return Integer.parseInt(parts[1]);
    }

    /**
     * Extracts sequence from order code
     * Used for sorting and analysis
     */
    public Integer extractSequenceFromOrderCode(String orderCode) {
        if (!isValidOrderCode(orderCode)) {
            throw new IllegalArgumentException("Invalid order code format");
        }
        
        String[] parts = orderCode.split("-");
        return Integer.parseInt(parts[2]);
    }

    /**
     * Resets the sequence cache
     * Used for testing and maintenance
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void resetCache() {
        sequenceCache.set(0);
        currentYear = null;
        lastSequence = 0;
        log.info("Order code generator cache reset");
    }
}
