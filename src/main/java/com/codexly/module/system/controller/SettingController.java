package com.codexly.module.system.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.system.dto.SettingDto;
import com.codexly.module.system.service.SettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/settings")
@RequiredArgsConstructor
@Tag(name = "System — Settings", description = "System configuration key-value store")
@SecurityRequirement(name = "bearerAuth")
public class SettingController {

    private final SettingService settingService;

    @Operation(summary = "List public settings")
    @GetMapping("/public")
    ResponseEntity<ResponseDto<List<SettingDto>>> findPublic() {
        return ResponseEntity.ok(ResponseDto.<List<SettingDto>>builder()
                .data(settingService.findPublic()).message("OK").code(200).build());
    }

    @Operation(summary = "List all settings")
    @GetMapping
    ResponseEntity<ResponseDto<List<SettingDto>>> findAll() {
        return ResponseEntity.ok(ResponseDto.<List<SettingDto>>builder()
                .data(settingService.findAll()).message("OK").code(200).build());
    }

    @Operation(summary = "Get setting by key")
    @GetMapping("/{key}")
    ResponseEntity<ResponseDto<SettingDto>> findByKey(@PathVariable String key) {
        return ResponseEntity.ok(ResponseDto.<SettingDto>builder()
                .data(settingService.findByKey(key)).message("OK").code(200).build());
    }

    @Operation(summary = "Create or update setting")
    @PutMapping
    ResponseEntity<ResponseDto<SettingDto>> upsert(@Valid @RequestBody SettingDto dto) {
        return ResponseEntity.ok(ResponseDto.<SettingDto>builder()
                .data(settingService.upsert(dto)).message("OK").code(200).build());
    }
}
