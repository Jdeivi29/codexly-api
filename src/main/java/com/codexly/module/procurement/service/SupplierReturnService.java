package com.codexly.module.procurement.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.inventory.dto.StockAdjustDto;
import com.codexly.module.inventory.service.StockService;
import com.codexly.module.procurement.dto.SupplierReturnDto;
import com.codexly.module.procurement.dto.SupplierReturnItemDto;
import com.codexly.module.procurement.entity.PuPurchaseOrderEntity;
import com.codexly.module.procurement.entity.PuSupplierReturnEntity;
import com.codexly.module.procurement.entity.PuSupplierReturnItemEntity;
import com.codexly.module.procurement.repository.PuSupplierReturnItemRepository;
import com.codexly.module.procurement.repository.PuSupplierReturnRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupplierReturnService {

    private final PuSupplierReturnRepository     returnRepository;
    private final PuSupplierReturnItemRepository returnItemRepository;
    private final PurchaseOrderService           purchaseOrderService;
    private final StockService                   stockService;
    private final SecurityUtil                   securityUtil;

    @Transactional(readOnly = true)
    public List<SupplierReturnDto> findByPurchaseOrder(UUID purchaseOrderId) {
        return returnRepository.findByPurchaseOrderIdOrderByCreatedAtDesc(purchaseOrderId)
                .stream().map(r -> toDto(r, returnItemRepository.findBySupplierReturnId(r.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public List<SupplierReturnDto> findByStatus(String status) {
        return returnRepository.findByStatusOrderByCreatedAtDesc(status)
                .stream().map(r -> toDto(r, returnItemRepository.findBySupplierReturnId(r.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public SupplierReturnDto findById(UUID id) {
        PuSupplierReturnEntity entity = findEntity(id);
        return toDto(entity, returnItemRepository.findBySupplierReturnId(id));
    }

    @Transactional
    public SupplierReturnDto create(SupplierReturnDto dto) {
        PuPurchaseOrderEntity order = purchaseOrderService.findEntity(dto.getPurchaseOrderId());
        if ("CANCELLED".equals(order.getStatus()))
            throw new BadRequestException("Cannot return goods for a cancelled purchase order");

        UUID actor = securityUtil.getCurrentUserId();
        PuSupplierReturnEntity entity = PuSupplierReturnEntity.builder()
                .purchaseOrderId(dto.getPurchaseOrderId())
                .supplierId(order.getSupplierId())
                .warehouseId(dto.getWarehouseId())
                .status("PENDING")
                .reason(dto.getReason())
                .notes(dto.getNotes())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        PuSupplierReturnEntity saved = returnRepository.save(entity);

        List<PuSupplierReturnItemEntity> items = dto.getItems().stream().map(i -> {
            PuSupplierReturnItemEntity item = PuSupplierReturnItemEntity.builder()
                    .supplierReturnId(saved.getId())
                    .variantId(i.getVariantId())
                    .quantity(i.getQuantity())
                    .unitPrice(i.getUnitPrice() != null ? i.getUnitPrice() : BigDecimal.ZERO)
                    .notes(i.getNotes())
                    .build();
            item.setCreatedBy(actor);
            return returnItemRepository.save(item);
        }).toList();

        return toDto(saved, items);
    }

    @Transactional
    public SupplierReturnDto approve(UUID id) {
        PuSupplierReturnEntity entity = findEntity(id);
        if (!"PENDING".equals(entity.getStatus()))
            throw new BadRequestException("Only PENDING supplier returns can be approved");

        entity.setStatus("APPROVED");
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        returnRepository.save(entity);

        returnItemRepository.findBySupplierReturnId(id).forEach(item ->
                stockService.adjustAvailable(StockAdjustDto.builder()
                        .variantId(item.getVariantId())
                        .warehouseId(entity.getWarehouseId())
                        .quantity(-item.getQuantity().longValue())
                        .notes("Supplier return " + id)
                        .build(), "SUPPLIER_RETURN"));

        return toDto(entity, returnItemRepository.findBySupplierReturnId(id));
    }

    @Transactional
    public SupplierReturnDto cancel(UUID id) {
        PuSupplierReturnEntity entity = findEntity(id);
        if ("APPROVED".equals(entity.getStatus()))
            throw new BadRequestException("Cannot cancel an already approved supplier return");
        entity.setStatus("CANCELLED");
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        returnRepository.save(entity);
        return toDto(entity, returnItemRepository.findBySupplierReturnId(id));
    }

    private PuSupplierReturnEntity findEntity(UUID id) {
        return returnRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Supplier return not found"));
    }

    private SupplierReturnDto toDto(PuSupplierReturnEntity e, List<PuSupplierReturnItemEntity> items) {
        return SupplierReturnDto.builder()
                .id(e.getId())
                .purchaseOrderId(e.getPurchaseOrderId())
                .supplierId(e.getSupplierId())
                .warehouseId(e.getWarehouseId())
                .status(e.getStatus())
                .reason(e.getReason())
                .notes(e.getNotes())
                .createdAt(e.getCreatedAt())
                .items(items.stream().map(i -> SupplierReturnItemDto.builder()
                        .id(i.getId())
                        .supplierReturnId(i.getSupplierReturnId())
                        .variantId(i.getVariantId())
                        .quantity(i.getQuantity())
                        .unitPrice(i.getUnitPrice())
                        .notes(i.getNotes())
                        .createdAt(i.getCreatedAt())
                        .build()).toList())
                .build();
    }
}
