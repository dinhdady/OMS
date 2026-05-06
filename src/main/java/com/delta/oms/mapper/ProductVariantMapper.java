package com.delta.oms.mapper;

import com.delta.oms.common.enums.VariantStatus;
import com.delta.oms.dto.response.ProductVariantResponse;
import com.delta.oms.entity.ProductVariant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductVariantMapper {
    
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "name", source = "variantName")
    @Mapping(target = "price", source = "sellingPrice")
    @Mapping(target = "active", expression = "java(mapStatusToActive(variant.getStatus()))")
    @Mapping(target = "color", ignore = true)
    @Mapping(target = "size", ignore = true)
    ProductVariantResponse toResponse(ProductVariant variant);
    
    default Boolean mapStatusToActive(VariantStatus status) {
        return status == VariantStatus.ACTIVE;
    }
}
