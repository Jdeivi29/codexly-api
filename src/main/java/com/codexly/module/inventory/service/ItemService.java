package com.codexly.module.inventory.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.inventory.dto.ItemDto;
import com.codexly.module.inventory.entity.InItemEntity;
import com.codexly.module.inventory.repository.InItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final InItemRepository itemRepository;
    private final SecurityUtil      securityUtil;

    @Transactional(readOnly = true)
    public ItemDto findBySerialNumber(String serialNumber) {
        return toDto(itemRepository.findBySerialNumber(serialNumber)
                .orElseThrow(() -> new NotFoundException("Item not found")));
    }

    @Transactional(readOnly = true)
    public List<ItemDto> findByWarehouseAndStatus(UUID warehouseId, String status) {
        return itemRepository.findByWarehouseIdAndStatus(warehouseId, status).stream().map(this::toDto).toList();
    }

    @Transactional
    public ItemDto create(ItemDto dto) {
        if (itemRepository.existsBySerialNumber(dto.getSerialNumber()))
            throw new ConflictException("Serial number already registered: " + dto.getSerialNumber());

        UUID actor = securityUtil.getCurrentUserId();
        InItemEntity entity = InItemEntity.builder()
                .serialNumber(dto.getSerialNumber())
                .variantId(dto.getVariantId())
                .warehouseId(dto.getWarehouseId())
                .purchasePrice(dto.getPurchasePrice())
                .status("AVAILABLE")
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(itemRepository.save(entity));
    }

    @Transactional
    public ItemDto updateStatus(UUID id, String status) {
        InItemEntity entity = itemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Item not found"));
        entity.setStatus(status);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(itemRepository.save(entity));
    }

    private ItemDto toDto(InItemEntity e) {
        return ItemDto.builder()
                .id(e.getId())
                .serialNumber(e.getSerialNumber())
                .variantId(e.getVariantId())
                .warehouseId(e.getWarehouseId())
                .purchasePrice(e.getPurchasePrice())
                .status(e.getStatus())
                .build();
    }
}
