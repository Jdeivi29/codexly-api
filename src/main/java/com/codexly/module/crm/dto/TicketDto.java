package com.codexly.module.crm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder
public class TicketDto {
    private UUID id;
    @NotNull private UUID customerId;
    @NotBlank private String subject;
    private String status;
    private String priority;
    private UUID assignedTo;
    private OffsetDateTime resolvedAt;
    private List<TicketMessageDto> messages;
}
