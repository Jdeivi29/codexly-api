package com.codexly.module.catalog.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "ca_subcategories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaSubcategoryEntity extends BaseEntity {

    @Column(nullable = false)
    private UUID categoryId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 200)
    private String description;
}
