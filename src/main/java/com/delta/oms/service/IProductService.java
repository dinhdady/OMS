package com.delta.oms.service;

import com.delta.oms.dto.ProductDTO;
import java.util.List;

/**
 * Interface for Product Service
 * Manages product CRUD operations
 */
public interface IProductService {

    /**
     * Retrieves all products
     *
     * @return List of all products
     */
    List<ProductDTO> getAllProducts();

    /**
     * Retrieves product by ID
     *
     * @param id Product ID
     * @return Product DTO
     * @throws Exception if product not found
     */
    ProductDTO getProductById(Long id) throws Exception;

    /**
     * Creates a new product
     * Validates SKU uniqueness
     *
     * @param dto Product data
     * @return Created product
     * @throws Exception if SKU already exists
     */
    ProductDTO createProduct(ProductDTO dto) throws Exception;

    /**
     * Updates existing product
     *
     * @param id Product ID
     * @param dto Updated product data
     * @return Updated product
     * @throws Exception if product not found
     */
    ProductDTO updateProduct(Long id, ProductDTO dto) throws Exception;

    /**
     * Deletes product by ID
     *
     * @param id Product ID
     * @throws Exception if product not found
     */
    void deleteProduct(Long id) throws Exception;
}