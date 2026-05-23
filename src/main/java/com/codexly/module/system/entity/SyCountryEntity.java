package com.codexly.module.system.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "sy_countries", schema = "codexly")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class SyCountryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 5)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 10)
    private String phoneCode;

    @Column(nullable = false)
    private Boolean isActive;
}
