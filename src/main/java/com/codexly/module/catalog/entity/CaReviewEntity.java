package com.codexly.module.catalog.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "ca_reviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaReviewEntity extends BaseEntity {

    @Column(nullable = false)
    private UUID productId;

    @Column
    private UUID customerId;

    @Column(nullable = false, length = 100)
    private String authorName;

    @Column(nullable = false)
    private Short rating;

    @Column(length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String body;

    @Column(nullable = false)
    private Integer helpful;

    @Column(nullable = false)
    private Integer notHelpful;

    @Column(nullable = false)
    private Boolean isVerified;
}
