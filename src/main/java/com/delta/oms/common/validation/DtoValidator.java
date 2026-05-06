package com.delta.oms.common.validation;

import com.delta.oms.common.exception.BusinessException;
import com.delta.oms.common.exception.DuplicateResourceException;
import com.delta.oms.common.exception.ResourceNotFoundException;
import com.delta.oms.dto.UserCreateDto;
import com.delta.oms.dto.UserUpdateDto;
import com.delta.oms.dto.ShippingAddressCreateDto;
import com.delta.oms.dto.ProductVariantCreateDto;
import com.delta.oms.repository.UserRepository;
import com.delta.oms.repository.ProductVariantRepository;
import com.delta.oms.repository.ShippingAddressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Utility class for validating DTOs before processing
 * This helps maintain clean separation of concerns and reusable validation logic
 */
@Component
@RequiredArgsConstructor
public class DtoValidator {

    private final UserRepository userRepository;
    private final ShippingAddressRepository shippingAddressRepository;
    private final ProductVariantRepository productVariantRepository;

    // User validations
    public void validateUserCreateDto(UserCreateDto dto) {
        // Check username uniqueness
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new DuplicateResourceException("User", "username", dto.getUsername());
        }

        // Check email uniqueness
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("User", "email", dto.getEmail());
        }

        // Validate password complexity
        validatePasswordComplexity(dto.getPassword());

        // Validate phone number format
        if (dto.getPhone() != null && !isValidPhoneNumber(dto.getPhone())) {
            throw new BusinessException("Invalid phone number format");
        }
    }

    public void validateUserUpdateDto(Long userId, UserUpdateDto dto) {
        // Check if user exists
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }

        // Check email uniqueness if being updated
        if (dto.getEmail() != null) {
            userRepository.findByEmail(dto.getEmail()).ifPresent(user -> {
                if (!user.getId().equals(userId)) {
                    throw new DuplicateResourceException("User", "email", dto.getEmail());
                }
            });
        }

        // Validate password complexity if being updated
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            validatePasswordComplexity(dto.getPassword());
        }

        // Validate phone number format if being updated
        if (dto.getPhone() != null && !isValidPhoneNumber(dto.getPhone())) {
            throw new BusinessException("Invalid phone number format");
        }
    }

    // ShippingAddress validations
    public void validateShippingAddressCreateDto(ShippingAddressCreateDto dto) {
        // Validate phone number format
        if (!isValidPhoneNumber(dto.getPhone())) {
            throw new BusinessException("Invalid phone number format");
        }

        // Check for duplicate address
        if (shippingAddressRepository.existsByCustomerIdAndRecipientNameAndPhoneAndDeletedAtIsNull(
                dto.getCustomerId(), dto.getRecipientName(), dto.getPhone())) {
            throw new DuplicateResourceException("ShippingAddress", "recipientName and phone", 
                    dto.getRecipientName() + " + " + dto.getPhone());
        }

        // Validate address completeness
        if (dto.getProvince() == null || dto.getProvince().trim().isEmpty()) {
            throw new BusinessException("Province is required");
        }
        if (dto.getDistrict() == null || dto.getDistrict().trim().isEmpty()) {
            throw new BusinessException("District is required");
        }
        if (dto.getWard() == null || dto.getWard().trim().isEmpty()) {
            throw new BusinessException("Ward is required");
        }
        if (dto.getStreetAddress() == null || dto.getStreetAddress().trim().isEmpty()) {
            throw new BusinessException("Street address is required");
        }
    }

    // ProductVariant validations
    public void validateProductVariantCreateDto(ProductVariantCreateDto dto) {
        // Check SKU uniqueness
        if (productVariantRepository.existsBySku(dto.getSku())) {
            throw new DuplicateResourceException("ProductVariant", "sku", dto.getSku());
        }

        // Validate selling price
        if (dto.getSellingPrice() == null || dto.getSellingPrice().doubleValue() <= 0) {
            throw new BusinessException("Selling price must be greater than 0");
        }

        // Validate stock quantity
        if (dto.getStockQuantity() == null || dto.getStockQuantity() < 0) {
            throw new BusinessException("Stock quantity cannot be negative");
        }

        // Validate low stock threshold
        if (dto.getLowStockThreshold() != null && dto.getLowStockThreshold() < 0) {
            throw new BusinessException("Low stock threshold cannot be negative");
        }

        // Validate SKU format
        if (!isValidSku(dto.getSku())) {
            throw new BusinessException("Invalid SKU format. SKU should contain only letters, numbers, and hyphens");
        }
    }

    // Utility validation methods
    private void validatePasswordComplexity(String password) {
        if (password == null || password.length() < 8) {
            throw new BusinessException("Password must be at least 8 characters long");
        }

        if (!password.matches(".*[0-9].*")) {
            throw new BusinessException("Password must contain at least one digit");
        }

        if (!password.matches(".*[a-z].*")) {
            throw new BusinessException("Password must contain at least one lowercase letter");
        }

        if (!password.matches(".*[A-Z].*")) {
            throw new BusinessException("Password must contain at least one uppercase letter");
        }

        if (!password.matches(".*[@#$%^&+=!].*")) {
            throw new BusinessException("Password must contain at least one special character (@#$%^&+=!)");
        }

        if (password.matches(".*\\s.*")) {
            throw new BusinessException("Password cannot contain whitespace");
        }
    }

    private boolean isValidPhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) return false;
        return phone.matches("^[+]?[0-9\\-\\s()]*$");
    }

    private boolean isValidSku(String sku) {
        if (sku == null || sku.trim().isEmpty()) return false;
        return sku.matches("^[A-Za-z0-9\\-]+$");
    }

    // Business logic validations
    public void validateStockAdjustment(Integer currentStock, Integer adjustment) {
        if (currentStock == null || adjustment == null) {
            throw new BusinessException("Stock values cannot be null");
        }

        if (currentStock + adjustment < 0) {
            throw new BusinessException("Stock adjustment would result in negative inventory");
        }
    }

    public void validateStockExport(Integer currentStock, Integer requestedQuantity) {
        if (currentStock == null || requestedQuantity == null) {
            throw new BusinessException("Stock values cannot be null");
        }

        if (requestedQuantity <= 0) {
            throw new BusinessException("Export quantity must be positive");
        }

        if (currentStock < requestedQuantity) {
            throw new BusinessException("Insufficient stock. Available: " + currentStock + ", Requested: " + requestedQuantity);
        }
    }

    public void validatePriceRange(Double price) {
        if (price == null) {
            throw new BusinessException("Price cannot be null");
        }

        if (price <= 0) {
            throw new BusinessException("Price must be greater than 0");
        }

        if (price > 999999.99) {
            throw new BusinessException("Price exceeds maximum allowed amount");
        }
    }

    public void validateEmailFormat(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new BusinessException("Email cannot be empty");
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new BusinessException("Invalid email format");
        }

        if (email.length() > 100) {
            throw new BusinessException("Email address is too long (maximum 100 characters)");
        }
    }

    public void validateUsernameFormat(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new BusinessException("Username cannot be empty");
        }

        if (username.length() < 3 || username.length() > 50) {
            throw new BusinessException("Username must be between 3 and 50 characters");
        }

        if (!username.matches("^[a-zA-Z0-9_]+$")) {
            throw new BusinessException("Username can only contain letters, numbers, and underscores");
        }
    }
}
