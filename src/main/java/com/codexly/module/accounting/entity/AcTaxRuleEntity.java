package com.codexly.module.accounting.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "ac_tax_rules", schema = "codexly")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AcTaxRuleEntity extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal rate;

    @Column(nullable = false, length = 20)
    private String type;
}
