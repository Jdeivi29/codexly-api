package com.codexly.module.catalog.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "ca_variant_images")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaVariantImageEntity extends BaseEntity {

    @Column(nullable = false)
    private UUID variantId;

    @Column(nullable = false, length = 500)
    private String url;

    @Column(nullable = false)
    private Short sortOrder;
}
