package com.codexly.module.reporting.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter @Builder
public class KpiTrendDto {
    private String     name;
    private LocalDate  currentFrom;
    private LocalDate  currentTo;
    private BigDecimal currentValue;
    private LocalDate  previousFrom;
    private LocalDate  previousTo;
    private BigDecimal previousValue;
    private BigDecimal changeAbsolute;
    private BigDecimal changePercent;
}
