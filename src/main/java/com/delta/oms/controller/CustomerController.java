package com.delta.oms.controller;

import com.delta.oms.dto.ApiResponse;
import com.delta.oms.dto.CustomerDTO;
import com.delta.oms.service.ICustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:3000"})
@PreAuthorize("hasAnyRole('ADMIN', 'SALES')")
public class CustomerController {

    private final ICustomerService customerService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CustomerDTO>>> getAllCustomers() {
        try {
            List<CustomerDTO> customers = customerService.getAllCustomers();
            return ResponseEntity.ok(new ApiResponse<>(true, customers, "Customers retrieved successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(new ApiResponse<>(false, null, e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerDTO>> getCustomerById(@PathVariable Long id) {
        try {
            CustomerDTO customer = customerService.getCustomerById(id);
            return ResponseEntity.ok(new ApiResponse<>(true, customer, "Customer retrieved successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(404)
                    .body(new ApiResponse<>(false, null, e.getMessage()));
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CustomerDTO>> createCustomer(@RequestBody CustomerDTO dto) {
        try {
            CustomerDTO customer = customerService.createCustomer(dto);
            return ResponseEntity.status(201)
                    .body(new ApiResponse<>(true, customer, "Customer created successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(400)
                    .body(new ApiResponse<>(false, null, e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CustomerDTO>> updateCustomer(@PathVariable Long id, @RequestBody CustomerDTO dto) {
        try {
            CustomerDTO customer = customerService.updateCustomer(id, dto);
            return ResponseEntity.ok(new ApiResponse<>(true, customer, "Customer updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(400)
                    .body(new ApiResponse<>(false, null, e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCustomer(@PathVariable Long id) {
        try {
            customerService.deleteCustomer(id);
            return ResponseEntity.ok(new ApiResponse<>(true, null, "Customer deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(400)
                    .body(new ApiResponse<>(false, null, e.getMessage()));
        }
    }

    @GetMapping("/search/{query}")
    public ResponseEntity<ApiResponse<List<CustomerDTO>>> searchCustomers(@PathVariable String query) {
        try {
            List<CustomerDTO> customers = customerService.searchCustomers(query);
            return ResponseEntity.ok(new ApiResponse<>(true, customers, "Search completed successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(400)
                    .body(new ApiResponse<>(false, null, e.getMessage()));
        }
    }
}
