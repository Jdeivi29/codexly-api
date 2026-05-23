package com.codexly.module.inventory.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.inventory.dto.StockAdjustDto;
import com.codexly.module.inventory.dto.TransferDto;
import com.codexly.module.inventory.dto.TransferItemDto;
import com.codexly.module.inventory.entity.InTransferEntity;
import com.codexly.module.inventory.entity.InTransferItemEntity;
import com.codexly.module.inventory.repository.InTransferItemRepository;
import com.codexly.module.inventory.repository.InTransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final InTransferRepository     transferRepository;
    private final InTransferItemRepository itemRepository;
    private final StockService             stockService;
    private final SecurityUtil             securityUtil;

    @Transactional(readOnly = true)
    public List<TransferDto> findByWarehouse(UUID warehouseId) {
        return transferRepository.findByFromWarehouseIdOrToWarehouseId(warehouseId, warehouseId)
                .stream().map(t -> toDto(t, itemRepository.findByTransferId(t.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public TransferDto findById(UUID id) {
        InTransferEntity entity = findEntity(id);
        return toDto(entity, itemRepository.findByTransferId(id));
    }

    @Transactional
    public TransferDto create(TransferDto dto) {
        if (dto.getFromWarehouseId().equals(dto.getToWarehouseId()))
            throw new BadRequestException("Source and destination warehouse must be different");

        UUID actor = securityUtil.getCurrentUserId();
        InTransferEntity entity = InTransferEntity.builder()
                .fromWarehouseId(dto.getFromWarehouseId())
                .toWarehouseId(dto.getToWarehouseId())
                .status("PENDING")
                .notes(dto.getNotes())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        InTransferEntity saved = transferRepository.save(entity);

        if (dto.getItems() != null) {
            dto.getItems().forEach(item -> itemRepository.save(InTransferItemEntity.builder()
                    .transferId(saved.getId())
                    .variantId(item.getVariantId())
                    .quantity(item.getQuantity())
                    .build()));
        }

        return toDto(saved, itemRepository.findByTransferId(saved.getId()));
    }

    @Transactional
    public TransferDto complete(UUID id) {
        InTransferEntity entity = findEntity(id);
        if (!"IN_TRANSIT".equals(entity.getStatus()))
            throw new BadRequestException("Transfer must be IN_TRANSIT to complete");

        List<InTransferItemEntity> items = itemRepository.findByTransferId(id);
        items.forEach(item -> {
            stockService.adjustAvailable(StockAdjustDto.builder()
                    .variantId(item.getVariantId())
                    .warehouseId(entity.getFromWarehouseId())
                    .quantity(-item.getQuantity())
                    .notes("Transfer out: " + id)
                    .build(), "TRANSFER_OUT");

            stockService.adjustAvailable(StockAdjustDto.builder()
                    .variantId(item.getVariantId())
                    .warehouseId(entity.getToWarehouseId())
                    .quantity(item.getQuantity())
                    .notes("Transfer in: " + id)
                    .build(), "TRANSFER_IN");
        });

        entity.setStatus("COMPLETED");
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        transferRepository.save(entity);
        return toDto(entity, items);
    }

    @Transactional
    public TransferDto updateStatus(UUID id, String status) {
        InTransferEntity entity = findEntity(id);
        entity.setStatus(status);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        transferRepository.save(entity);
        return toDto(entity, itemRepository.findByTransferId(id));
    }

    @Transactional
    public TransferDto cancel(UUID id) {
        InTransferEntity entity = findEntity(id);
        if ("COMPLETED".equals(entity.getStatus()))
            throw new BadRequestException("Cannot cancel a completed transfer");

        entity.setStatus("CANCELLED");
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        transferRepository.save(entity);
        return toDto(entity, itemRepository.findByTransferId(id));
    }

    private InTransferEntity findEntity(UUID id) {
        return transferRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Transfer not found"));
    }

    private TransferDto toDto(InTransferEntity e, List<InTransferItemEntity> items) {
        return TransferDto.builder()
                .id(e.getId())
                .fromWarehouseId(e.getFromWarehouseId())
                .toWarehouseId(e.getToWarehouseId())
                .status(e.getStatus())
                .notes(e.getNotes())
                .items(items.stream().map(i -> TransferItemDto.builder()
                        .id(i.getId())
                        .transferId(i.getTransferId())
                        .variantId(i.getVariantId())
                        .quantity(i.getQuantity())
                        .build()).toList())
                .build();
    }
}
