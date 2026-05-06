package com.delta.oms.service.impl;

import com.delta.oms.common.exception.DuplicateResourceException;
import com.delta.oms.common.exception.ResourceNotFoundException;
import com.delta.oms.dto.CustomerDTO;
import com.delta.oms.entity.Customer;
import com.delta.oms.repository.CustomerRepository;
import com.delta.oms.service.ICustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService implements ICustomerService {

    private final CustomerRepository customerRepository;
    @Override
    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAllActive().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    @Override
    public CustomerDTO getCustomerById(Long id) throws Exception {
        Customer customer = customerRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
        return toDTO(customer);
    }
    @Override
    public CustomerDTO createCustomer(CustomerDTO dto) throws Exception {
        validateCustomerUniqueness(dto.getEmail(), dto.getPhone(), null);

        Customer customer = Customer.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .city(dto.getCity())
                .state(dto.getState())
                .postalCode(dto.getPostalCode())
                .country(dto.getCountry())
                .build();

        Customer saved = customerRepository.save(customer);
        return toDTO(saved);
    }
    @Override
    public CustomerDTO updateCustomer(Long id, CustomerDTO dto) throws Exception {
        Customer customer = customerRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));

        validateCustomerUniqueness(dto.getEmail(), dto.getPhone(), customer);

        customer.setFirstName(dto.getFirstName());
        customer.setLastName(dto.getLastName());
        customer.setEmail(dto.getEmail());
        customer.setPhone(dto.getPhone());
        customer.setAddress(dto.getAddress());
        customer.setCity(dto.getCity());
        customer.setState(dto.getState());
        customer.setPostalCode(dto.getPostalCode());
        customer.setCountry(dto.getCountry());

        Customer updated = customerRepository.save(customer);
        return toDTO(updated);
    }
    @Override
    public void deleteCustomer(Long id) throws Exception {
        Customer customer = customerRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
        customer.setDeletedAt(LocalDateTime.now());
        customer.setDeleted(true);
        customerRepository.save(customer);
    }
    @Override
    public List<CustomerDTO> searchCustomers(String query) {
        return customerRepository.searchByNameOrPhone(query).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private void validateCustomerUniqueness(String email, String phone, Customer existingCustomer) {
        if (email != null && !email.isBlank()) {
            boolean emailTaken = customerRepository.existsByEmailAndDeletedAtIsNull(email)
                    && (existingCustomer == null || !email.equalsIgnoreCase(existingCustomer.getEmail()));
            if (emailTaken) {
                throw new DuplicateResourceException("Customer", "email", email);
            }
        }

        if (phone != null && !phone.isBlank()) {
            boolean phoneTaken = customerRepository.existsByPhoneAndDeletedAtIsNull(phone)
                    && (existingCustomer == null || !phone.equals(existingCustomer.getPhone()));
            if (phoneTaken) {
                throw new DuplicateResourceException("Customer", "phone", phone);
            }
        }
    }

    private CustomerDTO toDTO(Customer customer) {
        return new CustomerDTO(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getAddress(),
                customer.getCity(),
                customer.getState(),
                customer.getPostalCode(),
                customer.getCountry()
        );
    }
}
