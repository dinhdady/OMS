package com.delta.oms.entity;

import com.delta.oms.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "categories", indexes = {
        @Index(name = "idx_slug", columnList = "slug"),
        @Index(name = "idx_parent_id", columnList = "parent_category_id"),
        @Index(name = "idx_display_order", columnList = "display_order")
})
@Getter
@Setter
public class Category extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 500)
    private String imageUrl;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    // XÓA field này - gây duplicate column
    // @Column(name = "parent_category_id")
    // private Long parentCategoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_category_id", foreignKey = @ForeignKey(name = "fk_category_parent"))
    private Category parentCategory;

    @OneToMany(mappedBy = "parentCategory", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Category> subCategories;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY, cascade = CascadeType.DETACH)
    private List<Product> products;

    @PrePersist
    protected void onCreate() {
        if (displayOrder == null) {
            displayOrder = 0;
        }
        if (isActive == null) {
            isActive = true;
        }
    }

    // Helper method để lấy parent category ID (thay thế cho field đã xóa)
    @Transient
    public Long getParentCategoryId() {
        return parentCategory != null ? parentCategory.getId() : null;
    }
}