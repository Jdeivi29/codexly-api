package com.codexly.module.crm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class TicketMessageDto {
    private UUID id;
    @NotNull private UUID ticketId;
    private UUID authorId;
    @NotBlank private String body;
    private Boolean isInternal;
    private OffsetDateTime createdAt;
}
