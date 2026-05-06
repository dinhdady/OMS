package com.delta.oms.service.impl;

import com.delta.oms.common.exception.BusinessException;
import com.delta.oms.common.exception.DuplicateResourceException;
import com.delta.oms.common.exception.ResourceNotFoundException;
import com.delta.oms.dto.ShippingAddressCreateDto;
import com.delta.oms.dto.ShippingAddressDto;
import com.delta.oms.dto.ShippingAddressUpdateDto;
import com.delta.oms.entity.Customer;
import com.delta.oms.entity.ShippingAddress;
import com.delta.oms.repository.CustomerRepository;
import com.delta.oms.repository.ShippingAddressRepository;
import com.delta.oms.service.IShippingAddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ShippingAddressService implements IShippingAddressService {

    private final ShippingAddressRepository shippingAddressRepository;
    private final CustomerRepository customerRepository;
    @Override
    public ShippingAddressDto createShippingAddress(ShippingAddressCreateDto dto) {
        log.info("Creating shipping address for customer ID: {}", dto.getCustomerId());

        Customer customer = customerRepository.findActiveById(dto.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", dto.getCustomerId()));

        if (shippingAddressRepository.existsByCustomerIdAndRecipientNameAndPhoneAndDeletedAtIsNull(
                dto.getCustomerId(), dto.getRecipientName(), dto.getPhone())) {
            throw new DuplicateResourceException("ShippingAddress", "recipientName and phone",
                    dto.getRecipientName() + " + " + dto.getPhone());
        }

        ShippingAddress address = new ShippingAddress();
        address.setCustomer(customer);
        address.setLabel(dto.getLabel());
        address.setRecipientName(dto.getRecipientName());
        address.setPhone(dto.getPhone());
        address.setProvince(dto.getProvince());
        address.setDistrict(dto.getDistrict());
        address.setWard(dto.getWard());
        address.setStreetAddress(dto.getStreetAddress());
        // Sửa: dùng boolean, kiểm tra null và convert
        address.setDefault(dto.getIsDefault() != null && dto.getIsDefault());

        if (dto.getIsDefault() != null && dto.getIsDefault()) {
            shippingAddressRepository.unsetDefaultForOtherAddresses(dto.getCustomerId(), null);
        }

        ShippingAddress savedAddress = shippingAddressRepository.save(address);
        log.info("Shipping address created successfully with ID: {}", savedAddress.getId());

        return convertToDto(savedAddress);
    }
    @Override
    public ShippingAddressDto updateShippingAddress(Long id, ShippingAddressUpdateDto dto) {
        log.info("Updating shipping address with ID: {}", id);

        ShippingAddress address = shippingAddressRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ShippingAddress", "id", id));

        if (dto.getLabel() != null) {
            address.setLabel(dto.getLabel());
        }
        if (dto.getRecipientName() != null) {
            address.setRecipientName(dto.getRecipientName());
        }
        if (dto.getPhone() != null) {
            address.setPhone(dto.getPhone());
        }
        if (dto.getProvince() != null) {
            address.setProvince(dto.getProvince());
        }
        if (dto.getDistrict() != null) {
            address.setDistrict(dto.getDistrict());
        }
        if (dto.getWard() != null) {
            address.setWard(dto.getWard());
        }
        if (dto.getStreetAddress() != null) {
            address.setStreetAddress(dto.getStreetAddress());
        }

        // Sửa: handle default address change với boolean
        if (dto.getIsDefault() != null && dto.getIsDefault()) {
            shippingAddressRepository.unsetDefaultForOtherAddresses(address.getCustomer().getId(), id);
            address.setDefault(true);
        } else if (dto.getIsDefault() != null && !dto.getIsDefault()) {
            address.setDefault(false);
        }

        ShippingAddress updatedAddress = shippingAddressRepository.save(address);
        log.info("Shipping address updated successfully with ID: {}", updatedAddress.getId());

        return convertToDto(updatedAddress);
    }
    @Override
    public ShippingAddressDto getShippingAddressById(Long id) {
        ShippingAddress address = shippingAddressRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ShippingAddress", "id", id));
        return convertToDto(address);
    }
    @Override
    public List<ShippingAddressDto> getShippingAddressesByCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer", "id", customerId);
        }

        List<ShippingAddress> addresses = shippingAddressRepository.findByCustomerOrderByDefault(customerId);
        return addresses.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    @Override
    public ShippingAddressDto getDefaultShippingAddress(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer", "id", customerId);
        }

        return shippingAddressRepository.findDefaultByCustomer(customerId)
                .map(this::convertToDto)
                .orElseThrow(() -> new ResourceNotFoundException("Default shipping address not found for customer", "customerId", customerId));
    }
    @Override
    public void setDefaultShippingAddress(Long id) {
        log.info("Setting shipping address as default with ID: {}", id);

        ShippingAddress address = shippingAddressRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ShippingAddress", "id", id));

        shippingAddressRepository.unsetDefaultForOtherAddresses(address.getCustomer().getId(), id);

        // Sửa: set boolean true
        address.setDefault(true);
        shippingAddressRepository.save(address);

        log.info("Shipping address set as default successfully with ID: {}", id);
    }
    @Override
    public void deleteShippingAddress(Long id) {
        log.info("Soft deleting shipping address with ID: {}", id);

        ShippingAddress address = shippingAddressRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ShippingAddress", "id", id));

        long addressCount = shippingAddressRepository.countActiveByCustomer(address.getCustomer().getId());
        if (addressCount == 1) {
            throw new BusinessException("Cannot delete the only shipping address for a customer");
        }

        // Sửa: kiểm tra boolean với isDefault()
        if (address.isDefault()) {
            List<ShippingAddress> remainingAddresses = shippingAddressRepository.findByCustomerOrderByDefault(address.getCustomer().getId());
            remainingAddresses.stream()
                    .filter(addr -> !addr.getId().equals(id))
                    .findFirst()
                    .ifPresent(defaultAddr -> {
                        defaultAddr.setDefault(true);
                        shippingAddressRepository.save(defaultAddr);
                    });
        }

        address.setDeletedAt(LocalDateTime.now());
        shippingAddressRepository.save(address);

        log.info("Shipping address soft deleted successfully with ID: {}", id);
    }
    @Override
    public List<ShippingAddressDto> searchShippingAddresses(Long customerId, String search) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer", "id", customerId);
        }

        List<ShippingAddress> addresses = shippingAddressRepository.searchByCustomer(customerId, search);
        return addresses.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    private ShippingAddressDto convertToDto(ShippingAddress address) {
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
}
