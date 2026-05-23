package com.codexly.module.accounting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder
public class JournalDto {
    private UUID id;
    private UUID fiscalPeriodId;
    @NotNull  private UUID referenceId;
    @NotBlank private String referenceType;
    @NotBlank private String type;
    @NotBlank private String description;
    private UUID           reversedById;
    private Boolean        isReversed;
    private OffsetDateTime createdAt;
    @NotNull private List<JournalItemDto> items;
}
