package com.delta.oms.service.helper;

import com.delta.oms.dto.response.ShippingAddressSnapshotResponse;
import com.delta.oms.entity.ShippingAddress;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Helper class for managing shipping address snapshots
 * Serializes shipping addresses to JSON for order persistence
 * Maintains address history even if original address is changed or deleted
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ShippingAddressSnapshot {

    private final ObjectMapper objectMapper;

    /**
     * Serializes a ShippingAddress entity to JSON string
     * Used when creating order to preserve address at time of order
     * 
     * @param shippingAddress The shipping address to snapshot
     * @return JSON string representation of the address
     * @throws BusinessException if serialization fails
     */
    public String serializeToJson(ShippingAddress shippingAddress) {
        if (shippingAddress == null) {
            throw new IllegalArgumentException("Shipping address cannot be null");
        }

        try {
            ShippingAddressSnapshotResponse snapshot = convertToSnapshot(shippingAddress);
            String json = objectMapper.writeValueAsString(snapshot);
            
            log.debug("Serialized shipping address to JSON: {}", json);
            return json;
            
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize shipping address to JSON", e);
            throw new RuntimeException("Failed to serialize shipping address", e);
        }
    }

    /**
     * Deserializes JSON string to ShippingAddressSnapshotResponse
     * Used when retrieving order details to display address information
     * 
     * @param json JSON string representation of address
     * @return ShippingAddressSnapshotResponse object
     * @throws BusinessException if deserialization fails
     */
    public ShippingAddressSnapshotResponse deserializeFromJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw new IllegalArgumentException("JSON string cannot be null or empty");
        }

        try {
            ShippingAddressSnapshotResponse snapshot = objectMapper.readValue(json, ShippingAddressSnapshotResponse.class);
            
            // Ensure full address is constructed
            if (snapshot.getFullAddress() == null || snapshot.getFullAddress().trim().isEmpty()) {
                snapshot.setFullAddress(buildFullAddress(snapshot));
            }
            
            log.debug("Deserialized shipping address from JSON: {}", json);
            return snapshot;
            
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize shipping address from JSON: {}", json, e);
            throw new RuntimeException("Failed to deserialize shipping address", e);
        }
    }

    /**
     * Converts ShippingAddress entity to ShippingAddressSnapshotResponse
     * Creates a clean DTO without JPA annotations for serialization
     * 
     * @param shippingAddress The entity to convert
     * @return ShippingAddressSnapshotResponse DTO
     */
    private ShippingAddressSnapshotResponse convertToSnapshot(ShippingAddress shippingAddress) {
        ShippingAddressSnapshotResponse snapshot = new ShippingAddressSnapshotResponse();
        
        snapshot.setRecipientName(shippingAddress.getRecipientName());
        snapshot.setPhone(shippingAddress.getPhone());
        snapshot.setProvince(shippingAddress.getProvince());
        snapshot.setDistrict(shippingAddress.getDistrict());
        snapshot.setWard(shippingAddress.getWard());
        snapshot.setStreetAddress(shippingAddress.getStreetAddress());
        snapshot.setFullAddress(buildFullAddress(shippingAddress));
        
        return snapshot;
    }

    /**
     * Builds full address string from address components
     * Used for display purposes and shipping labels
     * 
     * @param shippingAddress The address to format
     * @return Formatted full address string
     */
    private String buildFullAddress(ShippingAddress shippingAddress) {
        StringBuilder fullAddress = new StringBuilder();
        
        if (shippingAddress.getStreetAddress() != null && !shippingAddress.getStreetAddress().trim().isEmpty()) {
            fullAddress.append(shippingAddress.getStreetAddress().trim());
        }
        
        if (shippingAddress.getWard() != null && !shippingAddress.getWard().trim().isEmpty()) {
            if (fullAddress.length() > 0) {
                fullAddress.append(", ");
            }
            fullAddress.append(shippingAddress.getWard().trim());
        }
        
        if (shippingAddress.getDistrict() != null && !shippingAddress.getDistrict().trim().isEmpty()) {
            if (fullAddress.length() > 0) {
                fullAddress.append(", ");
            }
            fullAddress.append(shippingAddress.getDistrict().trim());
        }
        
        if (shippingAddress.getProvince() != null && !shippingAddress.getProvince().trim().isEmpty()) {
            if (fullAddress.length() > 0) {
                fullAddress.append(", ");
            }
            fullAddress.append(shippingAddress.getProvince().trim());
        }
        
        return fullAddress.toString();
    }

    /**
     * Builds full address string from snapshot components
     * Overloaded method for snapshot objects
     * 
     * @param snapshot The snapshot to format
     * @return Formatted full address string
     */
    private String buildFullAddress(ShippingAddressSnapshotResponse snapshot) {
        StringBuilder fullAddress = new StringBuilder();
        
        if (snapshot.getStreetAddress() != null && !snapshot.getStreetAddress().trim().isEmpty()) {
            fullAddress.append(snapshot.getStreetAddress().trim());
        }
        
        if (snapshot.getWard() != null && !snapshot.getWard().trim().isEmpty()) {
            if (fullAddress.length() > 0) {
                fullAddress.append(", ");
            }
            fullAddress.append(snapshot.getWard().trim());
        }
        
        if (snapshot.getDistrict() != null && !snapshot.getDistrict().trim().isEmpty()) {
            if (fullAddress.length() > 0) {
                fullAddress.append(", ");
            }
            fullAddress.append(snapshot.getDistrict().trim());
        }
        
        if (snapshot.getProvince() != null && !snapshot.getProvince().trim().isEmpty()) {
            if (fullAddress.length() > 0) {
                fullAddress.append(", ");
            }
            fullAddress.append(snapshot.getProvince().trim());
        }
        
        return fullAddress.toString();
    }

    /**
     * Validates JSON format for shipping address snapshot
     * Used for data integrity checks
     * 
     * @param json JSON string to validate
     * @return true if valid JSON format, false otherwise
     */
    public boolean isValidJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return false;
        }

        try {
            objectMapper.readValue(json, ShippingAddressSnapshotResponse.class);
            return true;
        } catch (JsonProcessingException e) {
            log.debug("Invalid JSON format for shipping address: {}", json);
            return false;
        }
    }

    /**
     * Creates a minimal snapshot for testing purposes
     * Used in unit tests and development
     * 
     * @return Sample ShippingAddressSnapshotResponse
     */
    public ShippingAddressSnapshotResponse createSampleSnapshot() {
        ShippingAddressSnapshotResponse snapshot = new ShippingAddressSnapshotResponse();
        snapshot.setRecipientName("John Doe");
        snapshot.setPhone("0123456789");
        snapshot.setProvince("Hanoi");
        snapshot.setDistrict("Hoan Kiem");
        snapshot.setWard("Hang Bac");
        snapshot.setStreetAddress("123 Hang Bac Street");
        snapshot.setFullAddress("123 Hang Bac Street, Hang Bac, Hoan Kiem, Hanoi");
        return snapshot;
    }
}
