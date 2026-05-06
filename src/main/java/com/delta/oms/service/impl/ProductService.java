package com.delta.oms.service.impl;

import com.delta.oms.common.exception.DuplicateResourceException;
import com.delta.oms.common.exception.ResourceNotFoundException;
import com.delta.oms.dto.ProductDTO;
import com.delta.oms.entity.Category;
import com.delta.oms.entity.Product;
import com.delta.oms.entity.enums.ProductStatus;
import com.delta.oms.repository.CategoryRepository;
import com.delta.oms.repository.ProductRepository;
import com.delta.oms.service.IProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService implements IProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    @Override
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAllActive().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    @Override
    public ProductDTO getProductById(Long id) throws Exception {
        Product product = productRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        return toDTO(product);
    }
    @Override
    public ProductDTO createProduct(ProductDTO dto) throws Exception {
        if (productRepository.findBySku(dto.getSku()).isPresent()) {
            throw new DuplicateResourceException("Product", "sku", dto.getSku());
        }

        if (dto.getCategoryId() == null) {
            throw new IllegalArgumentException("categoryId is required");
        }

        Category category = categoryRepository.findActiveById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", dto.getCategoryId()));

        Product product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setSku(dto.getSku());
        product.setCategory(category);
        product.setStatus(dto.getStatus() != null ? dto.getStatus() : ProductStatus.ACTIVE);

        Product saved = productRepository.save(product);
        return toDTO(saved);
    }
    @Override
    public ProductDTO updateProduct(Long id, ProductDTO dto) throws Exception {
        Product product = productRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        if (dto.getStatus() != null) {
            product.setStatus(dto.getStatus());
        }
        if (dto.getCategoryId() != null) {
            Category category = categoryRepository.findActiveById(dto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", dto.getCategoryId()));
            product.setCategory(category);
        }
        product.setUpdatedAt(java.time.LocalDateTime.now());

        Product updated = productRepository.save(product);
        return toDTO(updated);
    }
    @Override
    public void deleteProduct(Long id) throws Exception {
        Product product = productRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        product.setDeletedAt(LocalDateTime.now());
        product.setDeleted(true);
        product.setStatus(ProductStatus.DISCONTINUED);
        productRepository.save(product);
    }

    private ProductDTO toDTO(Product product) {
        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getSku(),
                product.getCategory() != null ? product.getCategory().getId() : null,
                product.getCategory() != null ? product.getCategory().getName() : null,
                product.getStatus()
        );
    }
}
