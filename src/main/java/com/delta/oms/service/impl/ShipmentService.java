package com.delta.oms.service.impl;

import com.delta.oms.common.exception.BusinessException;
import com.delta.oms.common.exception.ResourceNotFoundException;
import com.delta.oms.dto.request.CreateShipmentRequest;
import com.delta.oms.dto.request.UpdateShipmentInfoRequest;
import com.delta.oms.dto.request.UpdateShipmentStatusRequest;
import com.delta.oms.dto.response.ShipmentResponse;
import com.delta.oms.entity.Order;
import com.delta.oms.entity.Shipment;
import com.delta.oms.entity.enums.OrderStatus;
import com.delta.oms.entity.enums.ShipmentStatus;
import com.delta.oms.repository.OrderRepository;
import com.delta.oms.repository.ShipmentRepository;
import com.delta.oms.service.IShipmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ShipmentService implements IShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final OrderRepository orderRepository;

    @Override
    public ShipmentResponse createShipment(CreateShipmentRequest request) {
        Order order = orderRepository.findByIdWithLock(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", request.getOrderId()));

        if (shipmentRepository.findByOrderId(order.getId()).isPresent()) {
            throw new BusinessException("Shipment already exists for this order");
        }

        if (!(order.getStatus() == OrderStatus.CONFIRMED
                || order.getStatus() == OrderStatus.PROCESSING
                || order.getStatus() == OrderStatus.SHIPPING)) {
            throw new BusinessException("Shipment can only be created for confirmed or processing orders");
        }

        Shipment shipment = Shipment.builder()
                .order(order)
                .trackingNumber(request.getTrackingNumber())
                .carrier(request.getCarrier())
                .status(ShipmentStatus.PENDING)
                .note(request.getNote())
                .estimatedDelivery(request.getEstimatedDelivery())
                .build();

        Shipment savedShipment = shipmentRepository.save(shipment);
        if (order.getStatus() == OrderStatus.CONFIRMED) {
            order.setStatus(OrderStatus.PROCESSING);
            orderRepository.save(order);
        }
        return toResponse(savedShipment);
    }

    @Override
    public ShipmentResponse updateShipmentInfo(Long shipmentId, UpdateShipmentInfoRequest request) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "id", shipmentId));

        if (request.getTrackingNumber() != null) {
            shipment.setTrackingNumber(request.getTrackingNumber());
        }
        if (request.getCarrier() != null) {
            shipment.setCarrier(request.getCarrier());
        }
        if (request.getEstimatedDelivery() != null) {
            shipment.setEstimatedDelivery(request.getEstimatedDelivery());
        }
        if (request.getNote() != null) {
            shipment.setNote(request.getNote());
        }

        if (request.getShippedAt() != null) {
            shipment.setShippedAt(request.getShippedAt());
            if (shipment.getStatus() == null || shipment.getStatus() == ShipmentStatus.PENDING) {
                shipment.setStatus(ShipmentStatus.SHIPPED);
            }
            Order order = shipment.getOrder();
            if (order.getStatus() == OrderStatus.CONFIRMED || order.getStatus() == OrderStatus.PROCESSING) {
                order.setStatus(OrderStatus.SHIPPING);
                orderRepository.save(order);
            }
        }

        return toResponse(shipmentRepository.save(shipment));
    }

    @Override
    public ShipmentResponse updateShipmentStatus(Long shipmentId, UpdateShipmentStatusRequest request) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "id", shipmentId));
        ShipmentStatus currentStatus = shipment.getStatus() != null ? shipment.getStatus() : ShipmentStatus.PENDING;
        ShipmentStatus newStatus = request.getStatus();

        if (!isValidTransition(currentStatus, newStatus)) {
            throw new BusinessException("Invalid shipment status transition from " + currentStatus + " to " + newStatus);
        }

        shipment.setStatus(newStatus);
        if (request.getNote() != null) {
            shipment.setNote(request.getNote());
        }

        Order order = shipment.getOrder();
        switch (newStatus) {
            case SHIPPED, IN_TRANSIT, OUT_FOR_DELIVERY -> {
                if (shipment.getShippedAt() == null) {
                    shipment.setShippedAt(LocalDateTime.now());
                }
                if (order.getStatus() == OrderStatus.CONFIRMED || order.getStatus() == OrderStatus.PROCESSING) {
                    order.setStatus(OrderStatus.SHIPPING);
                }
            }
            case DELIVERED -> {
                shipment.setActualDelivery(LocalDateTime.now());
                shipment.setDeliveredBy(request.getDeliveredBy());
                order.setStatus(OrderStatus.DELIVERED);
                order.setCompletedAt(LocalDateTime.now());
            }
            case FAILED -> {
                if (order.getStatus() == OrderStatus.SHIPPING) {
                    order.setStatus(OrderStatus.PROCESSING);
                }
            }
            case RETURNED -> {
                order.setStatus(OrderStatus.RETURNED);
            }
            default -> {
            }
        }

        orderRepository.save(order);
        return toResponse(shipmentRepository.save(shipment));
    }

    @Override
    @Transactional(readOnly = true)
    public ShipmentResponse getShipmentById(Long shipmentId) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "id", shipmentId));
        return toResponse(shipment);
    }

    @Override
    @Transactional(readOnly = true)
    public ShipmentResponse getShipmentByOrderId(Long orderId) {
        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "orderId", orderId));
        return toResponse(shipment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShipmentResponse> getShipmentsByStatus(String status) {
        ShipmentStatus shipmentStatus;
        try {
            shipmentStatus = ShipmentStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BusinessException("Invalid shipment status: " + status);
        }
        return shipmentRepository.findByStatus(shipmentStatus).stream()
                .map(this::toResponse)
                .toList();
    }

    private boolean isValidTransition(ShipmentStatus from, ShipmentStatus to) {
        return switch (from) {
            case PENDING -> to == ShipmentStatus.SHIPPED || to == ShipmentStatus.FAILED;
            case SHIPPED -> to == ShipmentStatus.IN_TRANSIT || to == ShipmentStatus.OUT_FOR_DELIVERY || to == ShipmentStatus.FAILED;
            case IN_TRANSIT -> to == ShipmentStatus.OUT_FOR_DELIVERY || to == ShipmentStatus.DELIVERED || to == ShipmentStatus.FAILED || to == ShipmentStatus.RETURNED;
            case OUT_FOR_DELIVERY -> to == ShipmentStatus.DELIVERED || to == ShipmentStatus.FAILED || to == ShipmentStatus.RETURNED;
            case DELIVERED, FAILED, RETURNED -> false;
        };
    }

    private ShipmentResponse toResponse(Shipment shipment) {
        ShipmentResponse response = new ShipmentResponse();
        response.setId(shipment.getId());
        response.setOrderId(shipment.getOrder().getId());
        response.setTrackingNumber(shipment.getTrackingNumber());
        response.setCarrier(shipment.getCarrier());
        response.setStatus(shipment.getStatus());
        response.setNote(shipment.getNote());
        response.setShippedAt(shipment.getShippedAt());
        response.setEstimatedDelivery(shipment.getEstimatedDelivery());
        response.setActualDelivery(shipment.getActualDelivery());
        response.setDeliveredBy(shipment.getDeliveredBy());
        response.setCreatedAt(shipment.getCreatedAt());
        response.setCreatedBy(shipment.getCreatedBy());
        return response;
    }
}
