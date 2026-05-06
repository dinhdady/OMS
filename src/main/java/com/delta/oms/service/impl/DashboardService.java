package com.delta.oms.service.impl;

import com.delta.oms.entity.Order;
import com.delta.oms.entity.enums.OrderStatus;
import com.delta.oms.repository.CustomerRepository;
import com.delta.oms.repository.OrderRepository;
import com.delta.oms.repository.ProductRepository;
import com.delta.oms.service.IDashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService implements IDashboardService {

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // Count statistics
        long totalCustomers = customerRepository.countActive();
        long totalProducts = productRepository.countActive();
        long totalOrders = orderRepository.count();

        // Revenue calculation
        BigDecimal totalRevenue = orderRepository.sumTotalAmountByStatus(OrderStatus.DELIVERED);
        List<Order> completedOrders = List.of();

        stats.put("totalCustomers", totalCustomers);
        stats.put("totalProducts", totalProducts);
        stats.put("totalOrders", totalOrders);
        stats.put("totalRevenue", totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        stats.put("completedOrders", orderRepository.findByStatus(OrderStatus.DELIVERED).size());

        return stats;
    }
}
