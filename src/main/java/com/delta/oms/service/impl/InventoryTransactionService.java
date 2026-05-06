package com.delta.oms.service.impl;

import com.delta.oms.common.exception.BusinessException;
import com.delta.oms.common.exception.ResourceNotFoundException;
import com.delta.oms.common.enums.TransactionType;
import com.delta.oms.dto.InventoryTransactionCreateDto;
import com.delta.oms.dto.InventoryTransactionDto;
import com.delta.oms.entity.InventoryTransaction;
import com.delta.oms.entity.ProductVariant;
import com.delta.oms.repository.InventoryTransactionRepository;
import com.delta.oms.repository.ProductVariantRepository;
import com.delta.oms.service.IInventoryTransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InventoryTransactionService implements IInventoryTransactionService {

    private final InventoryTransactionRepository inventoryTransactionRepository;
    private final ProductVariantRepository productVariantRepository;

    @Override
    public InventoryTransactionDto createInventoryTransaction(InventoryTransactionCreateDto dto, String createdBy) {
        log.info("Creating inventory transaction for variant ID: {}, type: {}, quantity: {}", 
                dto.getProductVariantId(), dto.getType(), dto.getQuantity());

        ProductVariant variant = productVariantRepository.findActiveById(dto.getProductVariantId())
                .orElseThrow(() -> new ResourceNotFoundException("ProductVariant", "id", dto.getProductVariantId()));

        Integer currentStock = variant.getStockQuantity();
        Integer newStock = currentStock + dto.getQuantity();

        // Validate stock doesn't go negative for export transactions
        if (dto.getType() == TransactionType.EXPORT_ORDER && newStock < 0) {
            throw new BusinessException("Insufficient stock. Available: " + currentStock + ", Required: " + Math.abs(dto.getQuantity()));
        }

        // Update variant stock
        variant.setStockQuantity(newStock);
        productVariantRepository.save(variant);

        // Create inventory transaction
        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setProductVariant(variant);
        transaction.setType(dto.getType());
        transaction.setQuantity(dto.getQuantity());
        transaction.setQuantityBefore(currentStock);
        transaction.setQuantityAfter(newStock);
        transaction.setReferenceType(dto.getReferenceType());
        transaction.setReferenceId(dto.getReferenceId());
        transaction.setNote(dto.getNote());
        transaction.setCreatedBy(createdBy);

        InventoryTransaction savedTransaction = inventoryTransactionRepository.save(transaction);
        log.info("Inventory transaction created successfully with ID: {}", savedTransaction.getId());

        return convertToDto(savedTransaction);
    }
    @Override
    public InventoryTransactionDto getInventoryTransactionById(Long id) {
        InventoryTransaction transaction = inventoryTransactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InventoryTransaction", "id", id));
        return convertToDto(transaction);
    }
    @Override
    public List<InventoryTransactionDto> getTransactionsByVariant(Long variantId) {
        // Validate variant exists
        if (!productVariantRepository.existsById(variantId)) {
            throw new ResourceNotFoundException("ProductVariant", "id", variantId);
        }

        List<InventoryTransaction> transactions = inventoryTransactionRepository.findByVariantOrderByCreatedAtDesc(variantId);
        return transactions.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    @Override
    public List<InventoryTransactionDto> getTransactionsByVariantAndType(Long variantId, TransactionType type) {
        // Validate variant exists
        if (!productVariantRepository.existsById(variantId)) {
            throw new ResourceNotFoundException("ProductVariant", "id", variantId);
        }

        List<InventoryTransaction> transactions = inventoryTransactionRepository.findByVariantAndType(variantId, type);
        return transactions.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    @Override
    public List<InventoryTransactionDto> getTransactionsSince(LocalDateTime since) {
        List<InventoryTransaction> transactions = inventoryTransactionRepository.findByVariantSince(null, since);
        return transactions.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    @Override
    public Page<InventoryTransactionDto> getTransactionsByType(TransactionType type, Pageable pageable) {
        Page<InventoryTransaction> transactions = inventoryTransactionRepository.findByType(type, pageable);
        return transactions.map(this::convertToDto);
    }
    @Override
    public List<InventoryTransactionDto> getTransactionsByReference(String referenceType, Long referenceId) {
        List<InventoryTransaction> transactions = inventoryTransactionRepository.findByReference(referenceType, referenceId);
        return transactions.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    @Override
    public Page<InventoryTransactionDto> searchTransactions(Long variantId, TransactionType type, String createdBy, 
                                                           LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        Page<InventoryTransaction> transactions = inventoryTransactionRepository.searchWithFilters(
                variantId, type, createdBy, startDate, endDate, pageable);
        return transactions.map(this::convertToDto);
    }
    @Override
    public List<InventoryTransactionDto> getUnexpectedStockChanges() {
        List<InventoryTransaction> transactions = inventoryTransactionRepository.findUnexpectedStockChanges();
        return transactions.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    @Override
    public void createImportTransaction(Long variantId, Integer quantity, String note, String createdBy) {
        InventoryTransactionCreateDto dto = new InventoryTransactionCreateDto();
        dto.setProductVariantId(variantId);
        dto.setType(TransactionType.IMPORT);
        dto.setQuantity(quantity);
        dto.setNote(note);
        dto.setReferenceType("MANUAL");

        createInventoryTransaction(dto, createdBy);
    }
    @Override
    public void createExportTransaction(Long variantId, Integer quantity, String note, String createdBy, 
                                       String referenceType, Long referenceId) {
        InventoryTransactionCreateDto dto = new InventoryTransactionCreateDto();
        dto.setProductVariantId(variantId);
        dto.setType(TransactionType.EXPORT_ORDER);
        dto.setQuantity(-Math.abs(quantity)); // Ensure negative for export
        dto.setNote(note);
        dto.setReferenceType(referenceType);
        dto.setReferenceId(referenceId);

        createInventoryTransaction(dto, createdBy);
    }
    @Override
    public void createDamageTransaction(Long variantId, Integer quantity, String note, String createdBy) {
        InventoryTransactionCreateDto dto = new InventoryTransactionCreateDto();
        dto.setProductVariantId(variantId);
        dto.setType(TransactionType.DAMAGE);
        dto.setQuantity(-Math.abs(quantity)); // Ensure negative for damage
        dto.setNote(note);
        dto.setReferenceType("MANUAL");

        createInventoryTransaction(dto, createdBy);
    }
    @Override
    public void createAdjustmentTransaction(Long variantId, Integer quantity, String note, String createdBy) {
        InventoryTransactionCreateDto dto = new InventoryTransactionCreateDto();
        dto.setProductVariantId(variantId);
        dto.setType(TransactionType.ADJUSTMENT);
        dto.setQuantity(quantity);
        dto.setNote(note);
        dto.setReferenceType("MANUAL");

        createInventoryTransaction(dto, createdBy);
    }
    private InventoryTransactionDto convertToDto(InventoryTransaction transaction) {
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
}
