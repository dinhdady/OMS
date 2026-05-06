package com.delta.oms.service;

import com.delta.oms.dto.CustomerDTO;
import java.util.List;

/**
 * Interface for Customer Service
 * Manages customer CRUD operations and search functionality
 */
public interface ICustomerService {

    /**
     * Retrieves all customers
     *
     * @return List of all customers
     */
    List<CustomerDTO> getAllCustomers();

    /**
     * Retrieves customer by ID
     *
     * @param id Customer ID
     * @return Customer DTO
     * @throws Exception if customer not found
     */
    CustomerDTO getCustomerById(Long id) throws Exception;

    /**
     * Creates a new customer
     *
     * @param dto Customer data
     * @return Created customer
     * @throws Exception if validation fails
     */
    CustomerDTO createCustomer(CustomerDTO dto) throws Exception;

    /**
     * Updates existing customer
     *
     * @param id Customer ID
     * @param dto Updated customer data
     * @return Updated customer
     * @throws Exception if customer not found
     */
    CustomerDTO updateCustomer(Long id, CustomerDTO dto) throws Exception;

    /**
     * Deletes customer by ID
     *
     * @param id Customer ID
     * @throws Exception if customer not found
     */
    void deleteCustomer(Long id) throws Exception;

    /**
     * Searches customers by name or phone
     *
     * @param query Search keyword
     * @return List of matching customers
     */
    List<CustomerDTO> searchCustomers(String query);
}