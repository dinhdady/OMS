package com.delta.oms.controller;

import com.delta.oms.common.dto.ApiResponse;
import com.delta.oms.common.enums.TransactionType;
import com.delta.oms.common.security.SecurityUtils;
import com.delta.oms.dto.InventoryTransactionCreateDto;
import com.delta.oms.dto.InventoryTransactionDto;
import com.delta.oms.service.IInventoryTransactionService;
import com.delta.oms.service.impl.InventoryTransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/inventory-transactions")
@RequiredArgsConstructor
public class InventoryTransactionController {

    private final IInventoryTransactionService inventoryTransactionService;

    private String currentUsername() {
        return SecurityUtils.getCurrentUsername().orElse("system");
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<InventoryTransactionDto>> createInventoryTransaction(
            @Valid @RequestBody InventoryTransactionCreateDto dto) {
        String currentUser = currentUsername();
        InventoryTransactionDto transactionDto = inventoryTransactionService.createInventoryTransaction(dto, currentUser);
        return ResponseEntity.ok(ApiResponse.success(transactionDto, "Inventory transaction created successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<InventoryTransactionDto>> getInventoryTransactionById(@PathVariable Long id) {
        InventoryTransactionDto transactionDto = inventoryTransactionService.getInventoryTransactionById(id);
        return ResponseEntity.ok(ApiResponse.success(transactionDto, "Inventory transaction retrieved successfully"));
    }

    @GetMapping("/variant/{variantId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<List<InventoryTransactionDto>>> getTransactionsByVariant(@PathVariable Long variantId) {
        List<InventoryTransactionDto> transactions = inventoryTransactionService.getTransactionsByVariant(variantId);
        return ResponseEntity.ok(ApiResponse.success(transactions, "Inventory transactions retrieved successfully"));
    }

    @GetMapping("/variant/{variantId}/type/{type}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<List<InventoryTransactionDto>>> getTransactionsByVariantAndType(
            @PathVariable Long variantId, @PathVariable TransactionType type) {
        List<InventoryTransactionDto> transactions = inventoryTransactionService.getTransactionsByVariantAndType(variantId, type);
        return ResponseEntity.ok(ApiResponse.success(transactions, "Inventory transactions retrieved successfully"));
    }

    @GetMapping("/since/{since}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<List<InventoryTransactionDto>>> getTransactionsSince(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime since) {
        List<InventoryTransactionDto> transactions = inventoryTransactionService.getTransactionsSince(since);
        return ResponseEntity.ok(ApiResponse.success(transactions, "Inventory transactions retrieved successfully"));
    }

    @GetMapping("/type/{type}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<Page<InventoryTransactionDto>>> getTransactionsByType(
            @PathVariable TransactionType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<InventoryTransactionDto> transactions = inventoryTransactionService.getTransactionsByType(type, pageable);
        return ResponseEntity.ok(ApiResponse.success(transactions, "Inventory transactions retrieved successfully"));
    }

    @GetMapping("/reference/{referenceType}/{referenceId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<List<InventoryTransactionDto>>> getTransactionsByReference(
            @PathVariable String referenceType, @PathVariable Long referenceId) {
        List<InventoryTransactionDto> transactions = inventoryTransactionService.getTransactionsByReference(referenceType, referenceId);
        return ResponseEntity.ok(ApiResponse.success(transactions, "Inventory transactions retrieved successfully"));
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<Page<InventoryTransactionDto>>> searchTransactions(
            @RequestParam(required = false) Long variantId,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) String createdBy,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<InventoryTransactionDto> transactions = inventoryTransactionService.searchTransactions(
                variantId, type, createdBy, startDate, endDate, pageable);
        return ResponseEntity.ok(ApiResponse.success(transactions, "Inventory transactions found"));
    }

    @GetMapping("/unexpected-changes")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<List<InventoryTransactionDto>>> getUnexpectedStockChanges() {
        List<InventoryTransactionDto> transactions = inventoryTransactionService.getUnexpectedStockChanges();
        return ResponseEntity.ok(ApiResponse.success(transactions, "Unexpected stock changes retrieved successfully"));
    }

    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> createImportTransaction(
            @RequestParam Long variantId,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String note) {
        String currentUser = currentUsername();
        inventoryTransactionService.createImportTransaction(variantId, quantity, note, currentUser);
        return ResponseEntity.ok(ApiResponse.success(null, "Import transaction created successfully"));
    }

    @PostMapping("/export")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> createExportTransaction(
            @RequestParam Long variantId,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String note,
            @RequestParam(required = false) String referenceType,
            @RequestParam(required = false) Long referenceId) {
        String currentUser = currentUsername();
        inventoryTransactionService.createExportTransaction(variantId, quantity, note, currentUser, referenceType, referenceId);
        return ResponseEntity.ok(ApiResponse.success(null, "Export transaction created successfully"));
    }

    @PostMapping("/damage")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> createDamageTransaction(
            @RequestParam Long variantId,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String note) {
        String currentUser = currentUsername();
        inventoryTransactionService.createDamageTransaction(variantId, quantity, note, currentUser);
        return ResponseEntity.ok(ApiResponse.success(null, "Damage transaction created successfully"));
    }

    @PostMapping("/adjustment")
    @PreAuthorize("hasRole('ADMIN') or hasRole('INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> createAdjustmentTransaction(
            @RequestParam Long variantId,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String note) {
        String currentUser = currentUsername();
        inventoryTransactionService.createAdjustmentTransaction(variantId, quantity, note, currentUser);
        return ResponseEntity.ok(ApiResponse.success(null, "Adjustment transaction created successfully"));
    }
}
