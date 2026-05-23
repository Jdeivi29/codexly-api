package com.codexly.module.sales.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder
public class CartDto {
    private UUID id;
    private UUID customerId;
    private List<CartItemDto> items;
}
