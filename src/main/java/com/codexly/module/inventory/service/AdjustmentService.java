package com.codexly.module.inventory.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.inventory.dto.AdjustmentDto;
import com.codexly.module.inventory.dto.AdjustmentItemDto;
import com.codexly.module.inventory.dto.StockAdjustDto;
import com.codexly.module.inventory.entity.InAdjustmentEntity;
import com.codexly.module.inventory.entity.InAdjustmentItemEntity;
import com.codexly.module.inventory.repository.InAdjustmentItemRepository;
import com.codexly.module.inventory.repository.InAdjustmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdjustmentService {

    private final InAdjustmentRepository     adjustmentRepository;
    private final InAdjustmentItemRepository itemRepository;
    private final StockService               stockService;
    private final SecurityUtil               securityUtil;

    @Transactional(readOnly = true)
    public List<AdjustmentDto> findByWarehouse(UUID warehouseId) {
        return adjustmentRepository.findByWarehouseIdOrderByCreatedAtDesc(warehouseId)
                .stream().map(a -> toDto(a, itemRepository.findByAdjustmentId(a.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public AdjustmentDto findById(UUID id) {
        InAdjustmentEntity entity = findEntity(id);
        return toDto(entity, itemRepository.findByAdjustmentId(id));
    }

    @Transactional
    public AdjustmentDto create(AdjustmentDto dto) {
        UUID actor = securityUtil.getCurrentUserId();
        InAdjustmentEntity entity = InAdjustmentEntity.builder()
                .warehouseId(dto.getWarehouseId())
                .reason(dto.getReason())
                .notes(dto.getNotes())
                .status("PENDING")
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        InAdjustmentEntity saved = adjustmentRepository.save(entity);

        if (dto.getItems() != null) {
            dto.getItems().forEach(item -> itemRepository.save(InAdjustmentItemEntity.builder()
                    .adjustmentId(saved.getId())
                    .variantId(item.getVariantId())
                    .quantity(item.getQuantity())
                    .type(item.getType())
                    .build()));
        }

        return toDto(saved, itemRepository.findByAdjustmentId(saved.getId()));
    }

    @Transactional
    public AdjustmentDto approve(UUID id) {
        InAdjustmentEntity entity = findEntity(id);
        if (!"PENDING".equals(entity.getStatus()))
            throw new BadRequestException("Adjustment is not pending");

        UUID actor = securityUtil.getCurrentUserId();
        List<InAdjustmentItemEntity> items = itemRepository.findByAdjustmentId(id);

        items.forEach(item -> {
            long qty = "ADD".equals(item.getType()) ? item.getQuantity() : -item.getQuantity();
            stockService.adjustAvailable(StockAdjustDto.builder()
                    .variantId(item.getVariantId())
                    .warehouseId(entity.getWarehouseId())
                    .quantity(qty)
                    .notes("Adjustment: " + entity.getReason())
                    .build(), "ADJUSTMENT");
        });

        entity.setStatus("APPROVED");
        entity.setApprovedBy(actor);
        entity.setApprovedAt(OffsetDateTime.now());
        entity.setUpdatedBy(actor);
        adjustmentRepository.save(entity);

        return toDto(entity, items);
    }

    @Transactional
    public AdjustmentDto reject(UUID id) {
        InAdjustmentEntity entity = findEntity(id);
        if (!"PENDING".equals(entity.getStatus()))
            throw new BadRequestException("Adjustment is not pending");

        entity.setStatus("REJECTED");
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        adjustmentRepository.save(entity);
        return toDto(entity, itemRepository.findByAdjustmentId(id));
    }

    private InAdjustmentEntity findEntity(UUID id) {
        return adjustmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Adjustment not found"));
    }

    private AdjustmentDto toDto(InAdjustmentEntity e, List<InAdjustmentItemEntity> items) {
        return AdjustmentDto.builder()
                .id(e.getId())
                .warehouseId(e.getWarehouseId())
                .reason(e.getReason())
                .notes(e.getNotes())
                .status(e.getStatus())
                .approvedBy(e.getApprovedBy())
                .approvedAt(e.getApprovedAt())
                .items(items.stream().map(i -> AdjustmentItemDto.builder()
                        .id(i.getId())
                        .adjustmentId(i.getAdjustmentId())
                        .variantId(i.getVariantId())
                        .quantity(i.getQuantity())
                        .type(i.getType())
                        .build()).toList())
                .build();
    }
}
