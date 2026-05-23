package com.codexly.module.catalog.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ca_spec_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaSpecTypeEntity extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 30)
    private String unit;
}
