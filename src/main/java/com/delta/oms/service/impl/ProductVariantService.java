package com.delta.oms.service.impl;

import com.delta.oms.common.exception.BusinessException;
import com.delta.oms.common.exception.DuplicateResourceException;
import com.delta.oms.common.exception.ResourceNotFoundException;
import com.delta.oms.common.security.SecurityUtils;
import com.delta.oms.dto.ProductVariantCreateDto;
import com.delta.oms.dto.ProductVariantDto;
import com.delta.oms.dto.ProductVariantUpdateDto;
import com.delta.oms.entity.InventoryTransaction;
import com.delta.oms.entity.Product;
import com.delta.oms.entity.ProductVariant;
import com.delta.oms.common.enums.TransactionType;
import com.delta.oms.repository.InventoryTransactionRepository;
import com.delta.oms.repository.ProductRepository;
import com.delta.oms.repository.ProductVariantRepository;
import com.delta.oms.service.IProductVariantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductVariantService implements IProductVariantService {

    private final ProductVariantRepository productVariantRepository;
    private final ProductRepository productRepository;
    private final InventoryTransactionRepository inventoryTransactionRepository;
    @Override
    public ProductVariantDto createProductVariant(ProductVariantCreateDto dto) {
        log.info("Creating product variant for product ID: {}", dto.getProductId());

        // Validate product exists
        Product product = productRepository.findActiveById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", dto.getProductId()));

        // Check SKU uniqueness
        if (productVariantRepository.existsBySku(dto.getSku())) {
            throw new DuplicateResourceException("ProductVariant", "sku", dto.getSku());
        }

        // Create product variant
        ProductVariant variant = new ProductVariant();
        variant.setProduct(product);
        variant.setVariantName(dto.getVariantName());
        variant.setSku(dto.getSku());
        variant.setSellingPrice(dto.getSellingPrice());
        variant.setStockQuantity(dto.getStockQuantity());
        variant.setLowStockThreshold(dto.getLowStockThreshold());
        variant.setImageUrl(dto.getImageUrl());
        variant.setStatus(dto.getStatus());

        ProductVariant savedVariant = productVariantRepository.save(variant);

        // Create inventory transaction for initial stock
        if (dto.getStockQuantity() > 0) {
            createInventoryTransaction(savedVariant, TransactionType.IMPORT, dto.getStockQuantity(), 
                    "Initial stock", "MANUAL", null);
        }

        log.info("Product variant created successfully with ID: {}", savedVariant.getId());
        return convertToDto(savedVariant);
    }
    @Override
    public ProductVariantDto updateProductVariant(Long id, ProductVariantUpdateDto dto) {
        log.info("Updating product variant with ID: {}", id);

        ProductVariant variant = productVariantRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProductVariant", "id", id));

        Integer oldStockQuantity = variant.getStockQuantity();

        // Check SKU uniqueness if SKU is being updated
        if (dto.getSku() != null && !dto.getSku().equals(variant.getSku())) {
            if (productVariantRepository.existsBySku(dto.getSku())) {
                throw new DuplicateResourceException("ProductVariant", "sku", dto.getSku());
            }
            variant.setSku(dto.getSku());
        }

        // Update fields
        if (dto.getVariantName() != null) {
            variant.setVariantName(dto.getVariantName());
        }
        if (dto.getSellingPrice() != null) {
            variant.setSellingPrice(dto.getSellingPrice());
        }
        if (dto.getLowStockThreshold() != null) {
            variant.setLowStockThreshold(dto.getLowStockThreshold());
        }
        if (dto.getImageUrl() != null) {
            variant.setImageUrl(dto.getImageUrl());
        }
        if (dto.getStatus() != null) {
            variant.setStatus(dto.getStatus());
        }

        // Handle stock quantity change
        if (dto.getStockQuantity() != null && !dto.getStockQuantity().equals(oldStockQuantity)) {
            int stockChange = dto.getStockQuantity() - oldStockQuantity;
            variant.setStockQuantity(dto.getStockQuantity());

            // Create inventory transaction for stock adjustment
            if (stockChange != 0) {
                createInventoryTransaction(variant, TransactionType.ADJUSTMENT, stockChange, 
                        "Manual stock adjustment", "MANUAL", null);
            }
        }

        ProductVariant updatedVariant = productVariantRepository.save(variant);
        log.info("Product variant updated successfully with ID: {}", updatedVariant.getId());

        return convertToDto(updatedVariant);
    }
    @Override
    public ProductVariantDto getProductVariantById(Long id) {
        ProductVariant variant = productVariantRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProductVariant", "id", id));
        return convertToDto(variant);
    }
    @Override
    public ProductVariantDto getProductVariantBySku(String sku) {
        ProductVariant variant = productVariantRepository.findActiveBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("ProductVariant", "sku", sku));
        return convertToDto(variant);
    }
    @Override
    public List<ProductVariantDto> getProductVariantsByProduct(Long productId) {
        // Validate product exists
        if (productRepository.findActiveById(productId).isEmpty()) {
            throw new ResourceNotFoundException("Product", "id", productId);
        }

        List<ProductVariant> variants = productVariantRepository.findActiveByProduct(productId);
        return variants.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    @Override
    public Page<ProductVariantDto> getAllProductVariants(Pageable pageable, String search) {
        Page<ProductVariant> variants;
        if (search != null && !search.trim().isEmpty()) {
            variants = productVariantRepository.searchActiveVariants(search.trim(), pageable);
        } else {
            variants = productVariantRepository.findAllActive(pageable);
        }
        return variants.map(this::convertToDto);
    }
    @Override
    public List<ProductVariantDto> getLowStockVariants() {
        List<ProductVariant> variants = productVariantRepository.findLowStockVariants();
        return variants.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    @Override
    public List<ProductVariantDto> getOutOfStockVariants() {
        List<ProductVariant> variants = productVariantRepository.findOutOfStockVariants();
        return variants.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    @Override
    public void adjustStock(Long variantId, Integer quantity, String note) {
        log.info("Adjusting stock for variant ID: {} by quantity: {}", variantId, quantity);

        ProductVariant variant = productVariantRepository.findActiveById(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("ProductVariant", "id", variantId));

        if (variant.getStockQuantity() + quantity < 0) {
            throw new BusinessException("Stock adjustment would result in negative inventory");
        }

        Integer oldStock = variant.getStockQuantity();
        variant.setStockQuantity(oldStock + quantity);
        productVariantRepository.save(variant);

        // Create inventory transaction
        createInventoryTransaction(variant, TransactionType.ADJUSTMENT, quantity, 
                note != null ? note : "Manual stock adjustment", "MANUAL", null);

        log.info("Stock adjusted successfully for variant ID: {}", variantId);
    }
    @Override
    public void deleteProductVariant(Long id) {
        log.info("Soft deleting product variant with ID: {}", id);

        ProductVariant variant = productVariantRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProductVariant", "id", id));

        // Check if variant has stock
        if (variant.getStockQuantity() > 0) {
            throw new BusinessException("Cannot delete variant with existing stock. Please adjust stock to zero first.");
        }

        variant.setDeletedAt(java.time.LocalDateTime.now());
        productVariantRepository.save(variant);

        log.info("Product variant soft deleted successfully with ID: {}", id);
    }

    private void createInventoryTransaction(ProductVariant variant, TransactionType type, 
                                          Integer quantity, String note, String referenceType, Long referenceId) {
        Integer quantityBefore = variant.getStockQuantity() - quantity;
        Integer quantityAfter = variant.getStockQuantity();

        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setProductVariant(variant);
        transaction.setType(type);
        transaction.setQuantity(quantity);
        transaction.setQuantityBefore(quantityBefore);
        transaction.setQuantityAfter(quantityAfter);
        transaction.setReferenceType(referenceType);
        transaction.setReferenceId(referenceId);
        transaction.setNote(note);
        transaction.setCreatedBy(SecurityUtils.getCurrentUsername().orElse("system"));

        inventoryTransactionRepository.save(transaction);
    }

    private ProductVariantDto convertToDto(ProductVariant variant) {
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
}
