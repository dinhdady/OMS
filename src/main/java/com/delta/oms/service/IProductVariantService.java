package com.delta.oms.service;

import com.delta.oms.dto.ProductVariantCreateDto;
import com.delta.oms.dto.ProductVariantDto;
import com.delta.oms.dto.ProductVariantUpdateDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Interface for Product Variant Service
 * Manages product variants with attributes like size, color, etc.
 * Includes inventory tracking and stock management
 */
public interface IProductVariantService {

    /**
     * Creates new product variant
     * Validates SKU uniqueness and product existence
     * Creates initial inventory transaction if stock > 0
     *
     * @param dto Variant creation data
     * @return Created variant DTO
     * @throws ResourceNotFoundException if product not found
     * @throws DuplicateResourceException if SKU exists
     */
    ProductVariantDto createProductVariant(ProductVariantCreateDto dto);

    /**
     * Updates existing product variant
     * Creates inventory transaction for stock changes
     *
     * @param id Variant ID
     * @param dto Update data
     * @return Updated variant DTO
     * @throws ResourceNotFoundException if variant not found
     */
    ProductVariantDto updateProductVariant(Long id, ProductVariantUpdateDto dto);

    /**
     * Retrieves variant by ID
     *
     * @param id Variant ID
     * @return Variant DTO
     * @throws ResourceNotFoundException if not found
     */
    ProductVariantDto getProductVariantById(Long id);

    /**
     * Retrieves variant by SKU
     *
     * @param sku Variant SKU
     * @return Variant DTO
     * @throws ResourceNotFoundException if not found
     */
    ProductVariantDto getProductVariantBySku(String sku);

    /**
     * Gets all variants for a product
     *
     * @param productId Product ID
     * @return List of variants
     * @throws ResourceNotFoundException if product not found
     */
    List<ProductVariantDto> getProductVariantsByProduct(Long productId);

    /**
     * Gets paginated list of all variants with optional search
     *
     * @param pageable Pagination parameters
     * @param search Search keyword (optional)
     * @return Page of variants
     */
    Page<ProductVariantDto> getAllProductVariants(Pageable pageable, String search);

    /**
     * Gets variants with stock below threshold
     *
     * @return List of low stock variants
     */
    List<ProductVariantDto> getLowStockVariants();

    /**
     * Gets variants with zero stock
     *
     * @return List of out-of-stock variants
     */
    List<ProductVariantDto> getOutOfStockVariants();

    /**
     * Adjusts stock quantity manually
     * Creates inventory transaction for audit trail
     *
     * @param variantId Variant ID
     * @param quantity Adjustment amount (positive or negative)
     * @param note Adjustment reason
     * @throws BusinessException if adjustment would cause negative stock
     * @throws ResourceNotFoundException if variant not found
     */
    void adjustStock(Long variantId, Integer quantity, String note);

    /**
     * Soft deletes product variant
     * Requires stock quantity to be zero
     *
     * @param id Variant ID
     * @throws BusinessException if variant has existing stock
     * @throws ResourceNotFoundException if variant not found
     */
    void deleteProductVariant(Long id);
}