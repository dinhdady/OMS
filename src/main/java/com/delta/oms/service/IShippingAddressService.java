package com.delta.oms.service;

import com.delta.oms.dto.ShippingAddressCreateDto;
import com.delta.oms.dto.ShippingAddressDto;
import com.delta.oms.dto.ShippingAddressUpdateDto;

import java.util.List;

/**
 * Interface for Shipping Address Service
 * Manages customer shipping addresses with default address support
 */
public interface IShippingAddressService {

    /**
     * Creates new shipping address for customer
     * Ensures only one default address per customer
     *
     * @param dto Address creation data
     * @return Created address DTO
     * @throws ResourceNotFoundException if customer not found
     * @throws DuplicateResourceException if duplicate address exists
     */
    ShippingAddressDto createShippingAddress(ShippingAddressCreateDto dto);

    /**
     * Updates existing shipping address
     *
     * @param id Address ID
     * @param dto Update data
     * @return Updated address DTO
     * @throws ResourceNotFoundException if address not found
     */
    ShippingAddressDto updateShippingAddress(Long id, ShippingAddressUpdateDto dto);

    /**
     * Retrieves shipping address by ID
     *
     * @param id Address ID
     * @return Address DTO
     * @throws ResourceNotFoundException if not found
     */
    ShippingAddressDto getShippingAddressById(Long id);

    /**
     * Gets all shipping addresses for a customer
     * Ordered with default address first
     *
     * @param customerId Customer ID
     * @return List of addresses
     * @throws ResourceNotFoundException if customer not found
     */
    List<ShippingAddressDto> getShippingAddressesByCustomer(Long customerId);

    /**
     * Gets default shipping address for customer
     *
     * @param customerId Customer ID
     * @return Default address DTO
     * @throws ResourceNotFoundException if no default address
     */
    ShippingAddressDto getDefaultShippingAddress(Long customerId);

    /**
     * Sets a shipping address as default for customer
     * Unsets any existing default address
     *
     * @param id Address ID to set as default
     * @throws ResourceNotFoundException if address not found
     */
    void setDefaultShippingAddress(Long id);

    /**
     * Soft deletes shipping address
     * Prevents deletion of last address for customer
     * If deleting default address, assigns new default
     *
     * @param id Address ID
     * @throws BusinessException if it's the only address
     * @throws ResourceNotFoundException if address not found
     */
    void deleteShippingAddress(Long id);

    /**
     * Searches shipping addresses by recipient name or phone
     *
     * @param customerId Customer ID
     * @param search Search keyword
     * @return List of matching addresses
     * @throws ResourceNotFoundException if customer not found
     */
    List<ShippingAddressDto> searchShippingAddresses(Long customerId, String search);
}