package com.codexly.module.catalog.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "ca_spec_options")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaSpecOptionEntity extends BaseEntity {

    @Column(nullable = false)
    private UUID specTypeId;

    @Column(nullable = false, length = 100)
    private String value;
}
