package com.delta.oms.controller;

import com.delta.oms.common.dto.ApiResponse;
import com.delta.oms.dto.ProductVariantCreateDto;
import com.delta.oms.dto.ProductVariantDto;
import com.delta.oms.dto.ProductVariantUpdateDto;
import com.delta.oms.service.IProductVariantService;
import com.delta.oms.service.impl.ProductVariantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product-variants")
@RequiredArgsConstructor
public class ProductVariantController {

    private final IProductVariantService productVariantService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<ProductVariantDto>> createProductVariant(
            @Valid @RequestBody ProductVariantCreateDto dto) {
        ProductVariantDto variantDto = productVariantService.createProductVariant(dto);
        return ResponseEntity.ok(ApiResponse.success(variantDto, "Product variant created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<ProductVariantDto>> updateProductVariant(
            @PathVariable Long id,
            @Valid @RequestBody ProductVariantUpdateDto dto) {
        ProductVariantDto variantDto = productVariantService.updateProductVariant(id, dto);
        return ResponseEntity.ok(ApiResponse.success(variantDto, "Product variant updated successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER') or hasRole('SALES')")
    public ResponseEntity<ApiResponse<ProductVariantDto>> getProductVariantById(@PathVariable Long id) {
        ProductVariantDto variantDto = productVariantService.getProductVariantById(id);
        return ResponseEntity.ok(ApiResponse.success(variantDto, "Product variant retrieved successfully"));
    }

    @GetMapping("/sku/{sku}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER') or hasRole('SALES')")
    public ResponseEntity<ApiResponse<ProductVariantDto>> getProductVariantBySku(@PathVariable String sku) {
        ProductVariantDto variantDto = productVariantService.getProductVariantBySku(sku);
        return ResponseEntity.ok(ApiResponse.success(variantDto, "Product variant retrieved successfully"));
    }

    @GetMapping("/product/{productId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER') or hasRole('SALES')")
    public ResponseEntity<ApiResponse<List<ProductVariantDto>>> getProductVariantsByProduct(@PathVariable Long productId) {
        List<ProductVariantDto> variants = productVariantService.getProductVariantsByProduct(productId);
        return ResponseEntity.ok(ApiResponse.success(variants, "Product variants retrieved successfully"));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER') or hasRole('SALES')")
    public ResponseEntity<ApiResponse<Page<ProductVariantDto>>> getAllProductVariants(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String search) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<ProductVariantDto> variants = productVariantService.getAllProductVariants(pageable, search);
        return ResponseEntity.ok(ApiResponse.success(variants, "Product variants retrieved successfully"));
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<List<ProductVariantDto>>> getLowStockVariants() {
        List<ProductVariantDto> variants = productVariantService.getLowStockVariants();
        return ResponseEntity.ok(ApiResponse.success(variants, "Low stock variants retrieved successfully"));
    }

    @GetMapping("/out-of-stock")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<List<ProductVariantDto>>> getOutOfStockVariants() {
        List<ProductVariantDto> variants = productVariantService.getOutOfStockVariants();
        return ResponseEntity.ok(ApiResponse.success(variants, "Out of stock variants retrieved successfully"));
    }

    @PostMapping("/{id}/adjust-stock")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> adjustStock(
            @PathVariable Long id,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String note) {
        productVariantService.adjustStock(id, quantity, note);
        return ResponseEntity.ok(ApiResponse.success(null, "Stock adjusted successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteProductVariant(@PathVariable Long id) {
        productVariantService.deleteProductVariant(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Product variant deleted successfully"));
    }
}
