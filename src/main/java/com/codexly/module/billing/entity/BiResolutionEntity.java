package com.codexly.module.billing.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "bi_resolutions", schema = "codexly")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class BiResolutionEntity extends BaseEntity {

    @Column(nullable = false, unique = true, length = 50)
    private String number;

    @Column(length = 10)
    private String prefix;

    @Column(nullable = false)
    private Long fromNumber;

    @Column(nullable = false)
    private Long toNumber;

    @Column(nullable = false)
    private Long currentNumber;

    @Column(nullable = false)
    private LocalDate validFrom;

    @Column(nullable = false)
    private LocalDate validUntil;
}
