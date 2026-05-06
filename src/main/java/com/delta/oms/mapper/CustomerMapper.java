package com.delta.oms.mapper;

import com.delta.oms.dto.response.CustomerResponse;
import com.delta.oms.entity.Customer;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for Customer entities and DTOs
 */
@Mapper(componentModel = "spring")
public interface CustomerMapper {
    
    CustomerResponse toResponse(Customer customer);
}
