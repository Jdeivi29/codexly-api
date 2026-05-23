package com.codexly.module.system.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.system.dto.CountryDto;
import com.codexly.module.system.service.CountryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/system/countries")
@RequiredArgsConstructor
@Tag(name = "System — Countries", description = "Country reference data")
@SecurityRequirement(name = "bearerAuth")
public class CountryController {

    private final CountryService countryService;

    @Operation(summary = "List active countries")
    @GetMapping
    ResponseEntity<ResponseDto<List<CountryDto>>> findAllActive() {
        return ResponseEntity.ok(ResponseDto.<List<CountryDto>>builder()
                .data(countryService.findAllActive()).message("OK").code(200).build());
    }

    @Operation(summary = "Get country by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<CountryDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<CountryDto>builder()
                .data(countryService.findById(id)).message("OK").code(200).build());
    }
}
