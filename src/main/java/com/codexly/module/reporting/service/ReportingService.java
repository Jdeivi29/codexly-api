package com.codexly.module.reporting.service;

import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.reporting.dto.KpiMetricDto;
import com.codexly.module.reporting.dto.KpiTrendDto;
import com.codexly.module.reporting.dto.SnapshotDto;
import com.codexly.module.reporting.entity.RpKpiMetricEntity;
import com.codexly.module.reporting.entity.RpSnapshotEntity;
import com.codexly.module.reporting.repository.RpKpiMetricRepository;
import com.codexly.module.reporting.repository.RpSnapshotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReportingService {

    private final RpSnapshotRepository  snapshotRepository;
    private final RpKpiMetricRepository kpiRepository;
    private final SecurityUtil           securityUtil;

    @Transactional(readOnly = true)
    public List<SnapshotDto> findSnapshotsByType(String type) {
        return snapshotRepository.findByType(type).stream().map(this::toSnapshotDto).toList();
    }

    @Transactional(readOnly = true)
    public List<SnapshotDto> findSnapshotsByTypeAndPeriod(String type, LocalDate from, LocalDate to) {
        return snapshotRepository
                .findByTypeAndPeriodFromGreaterThanEqualAndPeriodToLessThanEqual(type, from, to)
                .stream().map(this::toSnapshotDto).toList();
    }

    @Transactional(readOnly = true)
    public SnapshotDto findSnapshotById(UUID id) {
        return toSnapshotDto(snapshotRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Snapshot not found")));
    }

    @Transactional
    public SnapshotDto createSnapshot(SnapshotDto dto) {
        RpSnapshotEntity entity = RpSnapshotEntity.builder()
                .type(dto.getType())
                .periodFrom(dto.getPeriodFrom())
                .periodTo(dto.getPeriodTo())
                .data(dto.getData())
                .build();
        return toSnapshotDto(snapshotRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<KpiMetricDto> findKpiByName(String name) {
        return kpiRepository.findByName(name).stream().map(this::toKpiDto).toList();
    }

    @Transactional(readOnly = true)
    public List<KpiMetricDto> findKpiByPeriod(LocalDate from, LocalDate to) {
        return kpiRepository.findByPeriodFromGreaterThanEqualAndPeriodToLessThanEqual(from, to)
                .stream().map(this::toKpiDto).toList();
    }

    @Transactional(readOnly = true)
    public List<KpiMetricDto> findKpiByNameAndPeriod(String name, LocalDate from, LocalDate to) {
        return kpiRepository.findByNameAndPeriodFromGreaterThanEqualAndPeriodToLessThanEqual(name, from, to)
                .stream().map(this::toKpiDto).toList();
    }

    @Transactional(readOnly = true)
    public KpiTrendDto findKpiTrend(String name, LocalDate currentFrom, LocalDate currentTo,
                                    LocalDate previousFrom, LocalDate previousTo) {
        BigDecimal current = kpiRepository
                .findByNameAndPeriodFromGreaterThanEqualAndPeriodToLessThanEqual(name, currentFrom, currentTo)
                .stream().map(RpKpiMetricEntity::getValue).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal previous = kpiRepository
                .findByNameAndPeriodFromGreaterThanEqualAndPeriodToLessThanEqual(name, previousFrom, previousTo)
                .stream().map(RpKpiMetricEntity::getValue).reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal changeAbsolute = current.subtract(previous);
        BigDecimal changePercent  = previous.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : changeAbsolute.multiply(BigDecimal.valueOf(100))
                        .divide(previous, 2, java.math.RoundingMode.HALF_UP);

        return KpiTrendDto.builder()
                .name(name)
                .currentFrom(currentFrom).currentTo(currentTo).currentValue(current)
                .previousFrom(previousFrom).previousTo(previousTo).previousValue(previous)
                .changeAbsolute(changeAbsolute).changePercent(changePercent)
                .build();
    }

    @Transactional
    public KpiMetricDto recordKpi(KpiMetricDto dto) {
        RpKpiMetricEntity entity = RpKpiMetricEntity.builder()
                .name(dto.getName())
                .value(dto.getValue())
                .unit(dto.getUnit())
                .periodFrom(dto.getPeriodFrom())
                .periodTo(dto.getPeriodTo())
                .build();
        return toKpiDto(kpiRepository.save(entity));
    }

    private SnapshotDto toSnapshotDto(RpSnapshotEntity e) {
        return SnapshotDto.builder()
                .id(e.getId())
                .type(e.getType())
                .periodFrom(e.getPeriodFrom())
                .periodTo(e.getPeriodTo())
                .data(e.getData())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private KpiMetricDto toKpiDto(RpKpiMetricEntity e) {
        return KpiMetricDto.builder()
                .id(e.getId())
                .name(e.getName())
                .value(e.getValue())
                .unit(e.getUnit())
                .periodFrom(e.getPeriodFrom())
                .periodTo(e.getPeriodTo())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
