package com.codexly.module.system.service;

import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.system.dto.SettingDto;
import com.codexly.module.system.entity.SySettingEntity;
import com.codexly.module.system.repository.SySettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SettingService {

    private final SySettingRepository settingRepository;
    private final SecurityUtil         securityUtil;

    @Transactional(readOnly = true)
    public List<SettingDto> findPublic() {
        return settingRepository.findByIsPublicTrue().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<SettingDto> findAll() {
        return settingRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public SettingDto findByKey(String key) {
        return toDto(settingRepository.findByKey(key)
                .orElseThrow(() -> new NotFoundException("Setting not found: " + key)));
    }

    @Transactional
    public SettingDto upsert(SettingDto dto) {
        UUID actor = securityUtil.getCurrentUserId();
        SySettingEntity entity = settingRepository.findByKey(dto.getKey())
                .orElseGet(() -> {
                    SySettingEntity e = new SySettingEntity();
                    e.setKey(dto.getKey());
                    e.setIsPublic(dto.getIsPublic() != null ? dto.getIsPublic() : false);
                    return e;
                });
        entity.setValue(dto.getValue());
        entity.setDescription(dto.getDescription());
        if (dto.getIsPublic() != null) entity.setIsPublic(dto.getIsPublic());
        return toDto(settingRepository.save(entity));
    }

    private SettingDto toDto(SySettingEntity e) {
        return SettingDto.builder()
                .id(e.getId())
                .key(e.getKey())
                .value(e.getValue())
                .description(e.getDescription())
                .isPublic(e.getIsPublic())
                .build();
    }
}
