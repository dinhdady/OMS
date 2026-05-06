package com.delta.oms.entity;

import com.delta.oms.common.BaseEntity;
import com.delta.oms.entity.enums.ProductStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_sku", columnList = "sku"),
    @Index(name = "idx_category_id", columnList = "category_id"),
    @Index(name = "idx_status", columnList = "status")
})
@Getter
@Setter
public class Product extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, unique = true, length = 50)
    private String sku;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer stock;

    @Column(nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer reservedStock;

    @Column(columnDefinition = "DECIMAL(3,2) DEFAULT 0.00")
    private BigDecimal weight; // in kg

    @Column(length = 500)
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false, foreignKey = @ForeignKey(name = "fk_product_category"))
    private Category category;

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<ProductVariant> variants;
//
//    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY, cascade = CascadeType.DETACH)
//    private List<OrderItem> orderItems;

    @PrePersist
    protected void onCreate() {
        if (status == null) {
            status = ProductStatus.ACTIVE;
        }
        if (stock == null) {
            stock = 0;
        }
        if (reservedStock == null) {
            reservedStock = 0;
        }
    }

    public Integer getAvailableStock() {
        return stock - reservedStock;
    }
}
