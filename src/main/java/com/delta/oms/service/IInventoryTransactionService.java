package com.delta.oms.service;

import com.delta.oms.common.enums.TransactionType;
import com.delta.oms.dto.InventoryTransactionCreateDto;
import com.delta.oms.dto.InventoryTransactionDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Interface for Inventory Transaction Service
 * Manages inventory movement tracking and stock adjustments
 */
public interface IInventoryTransactionService {

    /**
     * Creates inventory transaction and updates stock quantity
     * Validates stock doesn't go negative for export transactions
     *
     * @param dto Transaction data
     * @param createdBy Username of creator
     * @return Created transaction DTO
     * @throws BusinessException if insufficient stock
     * @throws ResourceNotFoundException if variant not found
     */
    InventoryTransactionDto createInventoryTransaction(InventoryTransactionCreateDto dto, String createdBy);

    /**
     * Retrieves inventory transaction by ID
     *
     * @param id Transaction ID
     * @return Transaction DTO
     * @throws ResourceNotFoundException if not found
     */
    InventoryTransactionDto getInventoryTransactionById(Long id);

    /**
     * Gets all transactions for a specific product variant
     *
     * @param variantId Product variant ID
     * @return List of transactions
     * @throws ResourceNotFoundException if variant not found
     */
    List<InventoryTransactionDto> getTransactionsByVariant(Long variantId);

    /**
     * Gets transactions by variant and type
     *
     * @param variantId Product variant ID
     * @param type Transaction type
     * @return List of filtered transactions
     */
    List<InventoryTransactionDto> getTransactionsByVariantAndType(Long variantId, TransactionType type);

    /**
     * Gets transactions since specified date
     *
     * @param since Start date
     * @return List of recent transactions
     */
    List<InventoryTransactionDto> getTransactionsSince(LocalDateTime since);

    /**
     * Gets paginated transactions by type
     *
     * @param type Transaction type
     * @param pageable Pagination parameters
     * @return Page of transactions
     */
    Page<InventoryTransactionDto> getTransactionsByType(TransactionType type, Pageable pageable);

    /**
     * Gets transactions by reference (e.g., order or shipment)
     *
     * @param referenceType Reference entity type
     * @param referenceId Reference entity ID
     * @return List of related transactions
     */
    List<InventoryTransactionDto> getTransactionsByReference(String referenceType, Long referenceId);

    /**
     * Advanced search with multiple filters
     *
     * @param variantId Filter by variant
     * @param type Filter by transaction type
     * @param createdBy Filter by creator
     * @param startDate Filter by start date
     * @param endDate Filter by end date
     * @param pageable Pagination parameters
     * @return Page of matching transactions
     */
    Page<InventoryTransactionDto> searchTransactions(Long variantId, TransactionType type, String createdBy,
                                                     LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * Gets unexpected stock changes for audit
     *
     * @return List of unusual transactions
     */
    List<InventoryTransactionDto> getUnexpectedStockChanges();

    /**
     * Creates import transaction (adds stock)
     *
     * @param variantId Product variant ID
     * @param quantity Quantity to add (positive)
     * @param note Transaction note
     * @param createdBy Username of creator
     */
    void createImportTransaction(Long variantId, Integer quantity, String note, String createdBy);

    /**
     * Creates export transaction (removes stock)
     *
     * @param variantId Product variant ID
     * @param quantity Quantity to remove
     * @param note Transaction note
     * @param createdBy Username of creator
     * @param referenceType Reference type (ORDER, SHIPMENT)
     * @param referenceId Reference ID
     */
    void createExportTransaction(Long variantId, Integer quantity, String note, String createdBy,
                                 String referenceType, Long referenceId);

    /**
     * Creates damage transaction for damaged goods
     *
     * @param variantId Product variant ID
     * @param quantity Quantity damaged
     * @param note Transaction note
     * @param createdBy Username of creator
     */
    void createDamageTransaction(Long variantId, Integer quantity, String note, String createdBy);

    /**
     * Creates manual adjustment transaction
     *
     * @param variantId Product variant ID
     * @param quantity Adjustment amount (positive or negative)
     * @param note Transaction note
     * @param createdBy Username of creator
     */
    void createAdjustmentTransaction(Long variantId, Integer quantity, String note, String createdBy);
}