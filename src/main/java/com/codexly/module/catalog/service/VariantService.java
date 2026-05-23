package com.codexly.module.catalog.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.catalog.dto.VariantDto;
import com.codexly.module.catalog.dto.VariantImageDto;
import com.codexly.module.catalog.entity.CaVariantEntity;
import com.codexly.module.catalog.entity.CaVariantImageEntity;
import com.codexly.module.catalog.entity.CaVariantSpecOptionEntity;
import com.codexly.module.catalog.record.VariantDetailRow;
import com.codexly.module.catalog.repository.CaVariantImageRepository;
import com.codexly.module.catalog.repository.CaVariantRepository;
import com.codexly.module.catalog.repository.CaVariantSpecOptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class VariantService {

    private final CaVariantRepository            variantRepository;
    private final CaVariantImageRepository       imageRepository;
    private final CaVariantSpecOptionRepository  specOptionRepository;
    private final SecurityUtil                   securityUtil;

    @Transactional(readOnly = true)
    public List<VariantDto> findByProduct(UUID productId) {
        List<VariantDetailRow> rows = variantRepository.findDetailsByProductId(productId);
        return groupRows(rows);
    }

    @Transactional(readOnly = true)
    public VariantDto findById(UUID id) {
        CaVariantEntity entity = findEntity(id);
        List<VariantDetailRow> rows = variantRepository.findDetailsByProductId(entity.getProductId())
                .stream().filter(r -> r.getVariantId().equals(id)).toList();
        List<VariantImageDto> images = imageRepository.findByVariantIdOrderBySortOrder(id).stream()
                .map(i -> VariantImageDto.builder()
                        .id(i.getId())
                        .variantId(i.getVariantId())
                        .url(i.getUrl())
                        .sortOrder(i.getSortOrder())
                        .build())
                .toList();
        List<UUID> specOptionIds = specOptionRepository.findByVariantId(id).stream()
                .map(CaVariantSpecOptionEntity::getSpecOptionId).toList();
        return toDto(entity, specOptionIds, images);
    }

    @Transactional
    public VariantDto create(VariantDto dto) {
        if (variantRepository.existsBySku(dto.getSku()))
            throw new ConflictException("SKU already in use: " + dto.getSku());
        if (dto.getBarcode() != null && variantRepository.existsByBarcode(dto.getBarcode()))
            throw new ConflictException("Barcode already in use: " + dto.getBarcode());

        UUID actor = securityUtil.getCurrentUserId();
        CaVariantEntity entity = buildEntity(dto);
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        CaVariantEntity saved = variantRepository.save(entity);

        saveRelations(saved.getId(), dto, actor);
        return findById(saved.getId());
    }

    @Transactional
    public VariantDto update(UUID id, VariantDto dto) {
        CaVariantEntity entity = findEntity(id);
        UUID actor = securityUtil.getCurrentUserId();

        entity.setName(dto.getName());
        entity.setSku(dto.getSku());
        entity.setBarcode(dto.getBarcode());
        entity.setSalePrice(dto.getSalePrice());
        entity.setCostPrice(dto.getCostPrice());
        entity.setWeight(dto.getWeight());
        entity.setHeight(dto.getHeight());
        entity.setWidth(dto.getWidth());
        entity.setLength(dto.getLength());
        entity.setUpdatedBy(actor);
        variantRepository.save(entity);

        imageRepository.deleteByVariantId(id);
        specOptionRepository.deleteByVariantId(id);
        saveRelations(id, dto, actor);

        return findById(id);
    }

    @Transactional
    public void delete(UUID id) {
        findEntity(id);
        variantRepository.deleteById(id);
    }

    private void saveRelations(UUID variantId, VariantDto dto, UUID actor) {
        if (dto.getImages() != null) {
            dto.getImages().forEach(img -> {
                CaVariantImageEntity image = CaVariantImageEntity.builder()
                        .variantId(variantId)
                        .url(img.getUrl())
                        .sortOrder(img.getSortOrder() != null ? img.getSortOrder() : 0)
                        .build();
                image.setCreatedBy(actor);
                image.setUpdatedBy(actor);
                imageRepository.save(image);
            });
        }

        if (dto.getSpecOptionIds() != null) {
            dto.getSpecOptionIds().forEach(specOptionId -> {
                CaVariantSpecOptionEntity vso = CaVariantSpecOptionEntity.builder()
                        .variantId(variantId)
                        .specOptionId(specOptionId)
                        .build();
                specOptionRepository.save(vso);
            });
        }
    }

    private List<VariantDto> groupRows(List<VariantDetailRow> rows) {
        Map<UUID, VariantDto.VariantDtoBuilder> builders = new LinkedHashMap<>();
        Map<UUID, List<String>> specs = new LinkedHashMap<>();

        rows.forEach(r -> {
            UUID vid = r.getVariantId();
            builders.computeIfAbsent(vid, k -> VariantDto.builder()
                    .id(vid)
                    .sku(r.getSku())
                    .barcode(r.getBarcode())
                    .name(r.getName())
                    .salePrice(r.getSalePrice())
                    .costPrice(r.getCostPrice())
                    .isActive(r.getIsActive()));
            specs.computeIfAbsent(vid, k -> new ArrayList<>());
        });

        return builders.entrySet().stream()
                .map(e -> e.getValue().build())
                .toList();
    }

    private CaVariantEntity findEntity(UUID id) {
        return variantRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Variant not found"));
    }

    private CaVariantEntity buildEntity(VariantDto dto) {
        return CaVariantEntity.builder()
                .productId(dto.getProductId())
                .sku(dto.getSku())
                .barcode(dto.getBarcode())
                .name(dto.getName())
                .salePrice(dto.getSalePrice())
                .costPrice(dto.getCostPrice())
                .weight(dto.getWeight())
                .height(dto.getHeight())
                .width(dto.getWidth())
                .length(dto.getLength())
                .build();
    }

    private VariantDto toDto(CaVariantEntity e, List<UUID> specOptionIds, List<VariantImageDto> images) {
        return VariantDto.builder()
                .id(e.getId())
                .productId(e.getProductId())
                .sku(e.getSku())
                .barcode(e.getBarcode())
                .name(e.getName())
                .salePrice(e.getSalePrice())
                .costPrice(e.getCostPrice())
                .weight(e.getWeight())
                .height(e.getHeight())
                .width(e.getWidth())
                .length(e.getLength())
                .isActive(e.getIsActive())
                .specOptionIds(specOptionIds)
                .images(images)
                .build();
    }
}
