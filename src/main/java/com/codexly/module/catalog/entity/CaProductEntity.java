package com.codexly.module.catalog.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Array;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "ca_products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaProductEntity extends BaseEntity {

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Column(nullable = false, unique = true, length = 200)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private UUID subcategoryId;

    @Column
    private UUID brandId;

    @Column(nullable = false)
    private UUID supplierId;

    @Column(nullable = false)
    private Long salePrice;

    @Column
    private Long discountPrice;

    @Column(nullable = false)
    private Boolean hasDiscount;

    @Column(precision = 5, scale = 2)
    private BigDecimal discountPercentage;

    @Column(nullable = false)
    private Boolean hasWarranty;

    @Column
    private Short warrantyMonths;

    @Column(nullable = false)
    private Boolean isSerialized;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Array(length = 50)
    @Column(columnDefinition = "varchar(50)[]")
    private String[] tags;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal commission;
}
