package com.codexly.module.catalog.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class SpecGroupDto {
    private String specType;
    private String unit;
    private List<String> options;
}
