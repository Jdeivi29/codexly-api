package com.codexly.module.catalog.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
public class ReviewDto {
    private UUID id;
    @NotNull private UUID productId;
    private UUID customerId;
    @NotBlank private String authorName;
    @NotNull @Min(1) @Max(5) private Short rating;
    private String title;
    private String body;
    private Integer helpful;
    private Integer notHelpful;
    private Boolean isVerified;
}
