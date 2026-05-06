package com.delta.oms.common.mapper;

import com.delta.oms.entity.User;
import com.delta.oms.common.enums.UserStatus;
import com.delta.oms.common.enums.VariantStatus;
import com.delta.oms.common.enums.TransactionType;
import com.delta.oms.dto.*;
import com.delta.oms.entity.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for mapping between entities and DTOs
 * This helps maintain separation of concerns and makes the code more maintainable
 */
public class EntityMapper {

    // User mappings
    public static UserDto toUserDto(User user) {
        if (user == null) {
            return null;
        }

        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setPhone(user.getPhone());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setStatus(user.getStatus());
        dto.setRoles(user.getRoles().stream().map(Role::getName).collect(Collectors.toList()));
        dto.setLastLoginAt(user.getLastLoginAt());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        dto.setCreatedBy(user.getCreatedBy());
        dto.setUpdatedBy(user.getUpdatedBy());
        return dto;
    }

    public static List<UserDto> toUserDtoList(List<User> users) {
        return users.stream().map(EntityMapper::toUserDto).collect(Collectors.toList());
    }

    // ShippingAddress mappings
    public static ShippingAddressDto toShippingAddressDto(ShippingAddress address) {
        if (address == null) {
            return null;
        }

        ShippingAddressDto dto = new ShippingAddressDto();
        dto.setId(address.getId());
        dto.setCustomerId(address.getCustomer().getId());
        dto.setLabel(address.getLabel());
        dto.setRecipientName(address.getRecipientName());
        dto.setPhone(address.getPhone());
        dto.setProvince(address.getProvince());
        dto.setDistrict(address.getDistrict());
        dto.setWard(address.getWard());
        dto.setStreetAddress(address.getStreetAddress());
        // Sửa: dùng isDefault() thay vì getIsDefault()
        dto.setIsDefault(address.isDefault());
        dto.setCreatedAt(address.getCreatedAt());
        dto.setUpdatedAt(address.getUpdatedAt());
        dto.setCreatedBy(address.getCreatedBy());
        dto.setUpdatedBy(address.getUpdatedBy());
        return dto;
    }

    public static List<ShippingAddressDto> toShippingAddressDtoList(List<ShippingAddress> addresses) {
        return addresses.stream().map(EntityMapper::toShippingAddressDto).collect(Collectors.toList());
    }

    // ProductVariant mappings
    public static ProductVariantDto toProductVariantDto(ProductVariant variant) {
        if (variant == null) {
            return null;
        }

        ProductVariantDto dto = new ProductVariantDto();
        dto.setId(variant.getId());
        dto.setProductId(variant.getProduct().getId());
        dto.setProductName(variant.getProduct().getName());
        dto.setProductSku(variant.getProduct().getSku());
        dto.setVariantName(variant.getVariantName());
        dto.setSku(variant.getSku());
        dto.setSellingPrice(variant.getSellingPrice());
        dto.setStockQuantity(variant.getStockQuantity());
        dto.setLowStockThreshold(variant.getLowStockThreshold());
        dto.setImageUrl(variant.getImageUrl());
        dto.setStatus(variant.getStatus());
        dto.setIsLowStock(variant.getStockQuantity() <= variant.getLowStockThreshold());
        dto.setIsOutOfStock(variant.getStockQuantity() == 0);
        dto.setCreatedAt(variant.getCreatedAt());
        dto.setUpdatedAt(variant.getUpdatedAt());
        dto.setCreatedBy(variant.getCreatedBy());
        dto.setUpdatedBy(variant.getUpdatedBy());
        return dto;
    }

    public static List<ProductVariantDto> toProductVariantDtoList(List<ProductVariant> variants) {
        return variants.stream().map(EntityMapper::toProductVariantDto).collect(Collectors.toList());
    }

    // InventoryTransaction mappings
    public static InventoryTransactionDto toInventoryTransactionDto(InventoryTransaction transaction) {
        if (transaction == null) {
            return null;
        }

        InventoryTransactionDto dto = new InventoryTransactionDto();
        dto.setId(transaction.getId());
        dto.setProductVariantId(transaction.getProductVariant().getId());
        dto.setProductVariantSku(transaction.getProductVariant().getSku());
        dto.setProductVariantName(transaction.getProductVariant().getVariantName());
        dto.setProductName(transaction.getProductVariant().getProduct().getName());
        dto.setType(transaction.getType());
        dto.setQuantity(transaction.getQuantity());
        dto.setQuantityBefore(transaction.getQuantityBefore());
        dto.setQuantityAfter(transaction.getQuantityAfter());
        dto.setReferenceType(transaction.getReferenceType());
        dto.setReferenceId(transaction.getReferenceId());

        // Create display text for reference
        if (transaction.getReferenceType() != null && transaction.getReferenceId() != null) {
            dto.setReferenceDisplay(transaction.getReferenceType() + " #" + transaction.getReferenceId());
        }

        dto.setNote(transaction.getNote());
        dto.setCreatedBy(transaction.getCreatedBy());
        dto.setCreatedAt(transaction.getCreatedAt());
        return dto;
    }

    public static List<InventoryTransactionDto> toInventoryTransactionDtoList(List<InventoryTransaction> transactions) {
        return transactions.stream().map(EntityMapper::toInventoryTransactionDto).collect(Collectors.toList());
    }

    // Utility methods for enums
    public static String getUserStatusDisplay(UserStatus status) {
        if (status == null) return "Unknown";
        return status.name().charAt(0) + status.name().substring(1).toLowerCase();
    }

    public static String getVariantStatusDisplay(VariantStatus status) {
        if (status == null) return "Unknown";
        return status.name().charAt(0) + status.name().substring(1).toLowerCase();
    }

    public static String getTransactionTypeDisplay(TransactionType type) {
        if (type == null) return "Unknown";
        return type.name().charAt(0) + type.name().substring(1).toLowerCase();
    }

    // Address formatting utilities
    public static String formatFullAddress(ShippingAddress address) {
        if (address == null) return "";

        StringBuilder sb = new StringBuilder();
        sb.append(address.getStreetAddress());

        if (address.getWard() != null && !address.getWard().trim().isEmpty()) {
            sb.append(", ").append(address.getWard());
        }

        if (address.getDistrict() != null && !address.getDistrict().trim().isEmpty()) {
            sb.append(", ").append(address.getDistrict());
        }

        if (address.getProvince() != null && !address.getProvince().trim().isEmpty()) {
            sb.append(", ").append(address.getProvince());
        }

        return sb.toString();
    }

    // Stock status utilities
    public static String getStockStatus(Integer currentStock, Integer lowStockThreshold) {
        if (currentStock == null) return "Unknown";
        if (currentStock == 0) return "Out of Stock";
        if (lowStockThreshold != null && currentStock <= lowStockThreshold) return "Low Stock";
        return "In Stock";
    }

    // Validation utilities
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    public static boolean isValidPhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) return false;
        return phone.matches("^[+]?[0-9\\-\\s()]*$");
    }
}