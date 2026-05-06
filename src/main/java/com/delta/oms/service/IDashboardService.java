package com.delta.oms.service;

import java.util.Map;

/**
 * Interface for Dashboard Service
 * Provides statistics and metrics for dashboard display
 */
public interface IDashboardService {

    /**
     * Gets overall system statistics
     * Includes customer, product, order counts and revenue
     *
     * @return Map containing statistics data
     */
    Map<String, Object> getStatistics();
}