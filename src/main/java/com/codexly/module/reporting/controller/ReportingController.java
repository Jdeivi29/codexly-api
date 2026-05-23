package com.codexly.module.reporting.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.reporting.dto.KpiMetricDto;
import com.codexly.module.reporting.dto.KpiTrendDto;
import com.codexly.module.reporting.dto.SnapshotDto;
import com.codexly.module.reporting.service.ReportingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/reporting")
@RequiredArgsConstructor
@Tag(name = "Reporting", description = "Business snapshots and KPI metrics")
@SecurityRequirement(name = "bearerAuth")
public class ReportingController {

    private final ReportingService reportingService;

    @Operation(summary = "List snapshots by type")
    @GetMapping("/snapshots/{type}")
    ResponseEntity<ResponseDto<List<SnapshotDto>>> findSnapshotsByType(@PathVariable String type) {
        return ResponseEntity.ok(ResponseDto.<List<SnapshotDto>>builder()
                .data(reportingService.findSnapshotsByType(type)).message("OK").code(200).build());
    }

    @Operation(summary = "List snapshots by type and date range")
    @GetMapping("/snapshots/{type}/period")
    ResponseEntity<ResponseDto<List<SnapshotDto>>> findSnapshotsByTypeAndPeriod(
            @PathVariable String type,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ResponseDto.<List<SnapshotDto>>builder()
                .data(reportingService.findSnapshotsByTypeAndPeriod(type, from, to)).message("OK").code(200).build());
    }

    @Operation(summary = "Get snapshot by ID")
    @GetMapping("/snapshots/detail/{id}")
    ResponseEntity<ResponseDto<SnapshotDto>> findSnapshotById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<SnapshotDto>builder()
                .data(reportingService.findSnapshotById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create snapshot")
    @PostMapping("/snapshots")
    ResponseEntity<ResponseDto<SnapshotDto>> createSnapshot(@Valid @RequestBody SnapshotDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<SnapshotDto>builder()
                .data(reportingService.createSnapshot(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "List KPI metrics by period")
    @GetMapping("/kpi")
    ResponseEntity<ResponseDto<List<KpiMetricDto>>> findKpiByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ResponseDto.<List<KpiMetricDto>>builder()
                .data(reportingService.findKpiByPeriod(from, to)).message("OK").code(200).build());
    }

    @Operation(summary = "List KPI metrics by name")
    @GetMapping("/kpi/{name}")
    ResponseEntity<ResponseDto<List<KpiMetricDto>>> findKpiByName(@PathVariable String name) {
        return ResponseEntity.ok(ResponseDto.<List<KpiMetricDto>>builder()
                .data(reportingService.findKpiByName(name)).message("OK").code(200).build());
    }

    @Operation(summary = "Record KPI metric")
    @PostMapping("/kpi")
    ResponseEntity<ResponseDto<KpiMetricDto>> recordKpi(@Valid @RequestBody KpiMetricDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<KpiMetricDto>builder()
                .data(reportingService.recordKpi(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Get KPI trend comparison")
    @GetMapping("/kpi/{name}/trend")
    ResponseEntity<ResponseDto<KpiTrendDto>> findKpiTrend(
            @PathVariable String name,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate currentFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate currentTo,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate previousFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate previousTo) {
        return ResponseEntity.ok(ResponseDto.<KpiTrendDto>builder()
                .data(reportingService.findKpiTrend(name, currentFrom, currentTo, previousFrom, previousTo)).message("OK").code(200).build());
    }
}
