package com.delta.oms.controller;

import com.delta.oms.common.dto.ApiResponse;
import com.delta.oms.dto.ShippingAddressCreateDto;
import com.delta.oms.dto.ShippingAddressDto;
import com.delta.oms.dto.ShippingAddressUpdateDto;
import com.delta.oms.service.IShippingAddressService;
import com.delta.oms.service.impl.ShippingAddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shipping-addresses")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'SALES')")
public class ShippingAddressController {

    private final IShippingAddressService shippingAddressService;

    @PostMapping
    public ResponseEntity<ApiResponse<ShippingAddressDto>> createShippingAddress(
            @Valid @RequestBody ShippingAddressCreateDto dto) {
        ShippingAddressDto addressDto = shippingAddressService.createShippingAddress(dto);
        return ResponseEntity.ok(ApiResponse.success(addressDto, "Shipping address created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ShippingAddressDto>> updateShippingAddress(
            @PathVariable Long id,
            @Valid @RequestBody ShippingAddressUpdateDto dto) {
        ShippingAddressDto addressDto = shippingAddressService.updateShippingAddress(id, dto);
        return ResponseEntity.ok(ApiResponse.success(addressDto, "Shipping address updated successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ShippingAddressDto>> getShippingAddressById(@PathVariable Long id) {
        ShippingAddressDto addressDto = shippingAddressService.getShippingAddressById(id);
        return ResponseEntity.ok(ApiResponse.success(addressDto, "Shipping address retrieved successfully"));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<ShippingAddressDto>>> getShippingAddressesByCustomer(
            @PathVariable Long customerId) {
        List<ShippingAddressDto> addresses = shippingAddressService.getShippingAddressesByCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.success(addresses, "Shipping addresses retrieved successfully"));
    }

    @GetMapping("/customer/{customerId}/default")
    public ResponseEntity<ApiResponse<ShippingAddressDto>> getDefaultShippingAddress(@PathVariable Long customerId) {
        ShippingAddressDto addressDto = shippingAddressService.getDefaultShippingAddress(customerId);
        return ResponseEntity.ok(ApiResponse.success(addressDto, "Default shipping address retrieved successfully"));
    }

    @PostMapping("/{id}/set-default")
    public ResponseEntity<ApiResponse<Void>> setDefaultShippingAddress(@PathVariable Long id) {
        shippingAddressService.setDefaultShippingAddress(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Shipping address set as default successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteShippingAddress(@PathVariable Long id) {
        shippingAddressService.deleteShippingAddress(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Shipping address deleted successfully"));
    }

    @GetMapping("/customer/{customerId}/search")
    public ResponseEntity<ApiResponse<List<ShippingAddressDto>>> searchShippingAddresses(
            @PathVariable Long customerId,
            @RequestParam String search) {
        List<ShippingAddressDto> addresses = shippingAddressService.searchShippingAddresses(customerId, search);
        return ResponseEntity.ok(ApiResponse.success(addresses, "Shipping addresses found"));
    }
}
