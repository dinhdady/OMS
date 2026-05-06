package com.delta.oms.controller;

import com.delta.oms.common.dto.ApiResponse;
import com.delta.oms.dto.request.CreateShipmentRequest;
import com.delta.oms.dto.request.UpdateShipmentInfoRequest;
import com.delta.oms.dto.request.UpdateShipmentStatusRequest;
import com.delta.oms.dto.response.ShipmentResponse;
import com.delta.oms.service.IShipmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shipments")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'SALES', 'INVENTORY_MANAGER')")
public class ShipmentController {

    private final IShipmentService shipmentService;

    @PostMapping
    public ResponseEntity<ApiResponse<ShipmentResponse>> createShipment(@Valid @RequestBody CreateShipmentRequest request) {
        ShipmentResponse response = shipmentService.createShipment(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Shipment created successfully"));
    }

    @PutMapping("/{shipmentId}/info")
    public ResponseEntity<ApiResponse<ShipmentResponse>> updateShipmentInfo(
            @PathVariable Long shipmentId,
            @Valid @RequestBody UpdateShipmentInfoRequest request) {
        ShipmentResponse response = shipmentService.updateShipmentInfo(shipmentId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Shipment info updated successfully"));
    }

    @PatchMapping("/{shipmentId}/status")
    public ResponseEntity<ApiResponse<ShipmentResponse>> updateShipmentStatus(
            @PathVariable Long shipmentId,
            @Valid @RequestBody UpdateShipmentStatusRequest request) {
        ShipmentResponse response = shipmentService.updateShipmentStatus(shipmentId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Shipment status updated successfully"));
    }

    @GetMapping("/{shipmentId}")
    public ResponseEntity<ApiResponse<ShipmentResponse>> getShipmentById(@PathVariable Long shipmentId) {
        ShipmentResponse response = shipmentService.getShipmentById(shipmentId);
        return ResponseEntity.ok(ApiResponse.success(response, "Shipment retrieved successfully"));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<ShipmentResponse>> getShipmentByOrderId(@PathVariable Long orderId) {
        ShipmentResponse response = shipmentService.getShipmentByOrderId(orderId);
        return ResponseEntity.ok(ApiResponse.success(response, "Shipment retrieved successfully"));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<ShipmentResponse>>> getShipmentsByStatus(@PathVariable String status) {
        List<ShipmentResponse> response = shipmentService.getShipmentsByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(response, "Shipments retrieved successfully"));
    }
}
