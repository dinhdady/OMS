package com.delta.oms.service;

import com.delta.oms.dto.request.CreateShipmentRequest;
import com.delta.oms.dto.request.UpdateShipmentInfoRequest;
import com.delta.oms.dto.request.UpdateShipmentStatusRequest;
import com.delta.oms.dto.response.ShipmentResponse;

import java.util.List;

public interface IShipmentService {
    ShipmentResponse createShipment(CreateShipmentRequest request);

    ShipmentResponse updateShipmentInfo(Long shipmentId, UpdateShipmentInfoRequest request);

    ShipmentResponse updateShipmentStatus(Long shipmentId, UpdateShipmentStatusRequest request);

    ShipmentResponse getShipmentById(Long shipmentId);

    ShipmentResponse getShipmentByOrderId(Long orderId);

    List<ShipmentResponse> getShipmentsByStatus(String status);
}
