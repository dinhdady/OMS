package com.delta.oms.controller;

import com.delta.oms.dto.ApiResponse;
import com.delta.oms.service.IDashboardService;
import com.delta.oms.service.impl.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:3000"})
@PreAuthorize("hasAnyRole('ADMIN', 'SALES', 'INVENTORY_MANAGER')")
public class StatisticsController {

    private final IDashboardService dashboardService;

    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatistics() {
        try {
            Map<String, Object> stats = dashboardService.getStatistics();
            return ResponseEntity.ok(new ApiResponse<>(true, stats, "Statistics retrieved successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(new ApiResponse<>(false, null, e.getMessage()));
        }
    }
}
