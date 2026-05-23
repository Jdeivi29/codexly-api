package com.codexly.module.returns.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder
public class ReturnDto {
    private UUID id;
    @NotNull private UUID orderId;
    private String type;
    private String status;
    private String notes;
    private OffsetDateTime createdAt;
    @NotNull private List<ReturnItemDto> items;
}
