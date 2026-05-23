package com.codexly.module.crm.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "cr_addresses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrAddressEntity extends BaseEntity {

    @Column(nullable = false)
    private UUID customerId;

    @Column(nullable = false, length = 50)
    private String label;

    @Column(nullable = false, length = 200)
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String province;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(length = 20)
    private String postalCode;

    @Column(nullable = false)
    private Boolean isDefault;
}
