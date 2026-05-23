package com.codexly.module.iam.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ia_roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IaRoleEntity extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;

    @Column
    private String description;
}
