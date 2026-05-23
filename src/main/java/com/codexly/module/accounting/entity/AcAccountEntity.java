package com.codexly.module.accounting.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "ac_accounts", schema = "codexly")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AcAccountEntity extends BaseEntity {

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false, length = 15)
    private String type;

    private UUID parentId;

    @Column(nullable = false)
    private Integer level;

    @Column(nullable = false)
    private Boolean isPostable;

    @Column(length = 200)
    private String description;
}
