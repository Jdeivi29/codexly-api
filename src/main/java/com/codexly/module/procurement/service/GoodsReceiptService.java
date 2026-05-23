package com.codexly.module.procurement.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.inventory.dto.StockAdjustDto;
import com.codexly.module.inventory.service.StockService;
import com.codexly.module.procurement.dto.GoodsReceiptDto;
import com.codexly.module.procurement.dto.SupplierInvoiceDto;
import com.codexly.module.procurement.dto.GoodsReceiptItemDto;
import com.codexly.module.procurement.entity.PuGoodsReceiptEntity;
import com.codexly.module.procurement.entity.PuGoodsReceiptItemEntity;
import com.codexly.module.procurement.entity.PuPurchaseItemEntity;
import com.codexly.module.procurement.entity.PuPurchaseOrderEntity;
import com.codexly.module.procurement.repository.PuGoodsReceiptItemRepository;
import com.codexly.module.procurement.repository.PuGoodsReceiptRepository;
import com.codexly.module.procurement.repository.PuPurchaseItemRepository;
import com.codexly.module.procurement.repository.PuPurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GoodsReceiptService {

    private final PuGoodsReceiptRepository     receiptRepository;
    private final PuGoodsReceiptItemRepository receiptItemRepository;
    private final PuPurchaseItemRepository     purchaseItemRepository;
    private final PuPurchaseOrderRepository    purchaseOrderRepository;
    private final PurchaseOrderService         purchaseOrderService;
    private final SupplierInvoiceService       supplierInvoiceService;
    private final StockService                 stockService;
    private final SecurityUtil                 securityUtil;

    @Transactional(readOnly = true)
    public List<GoodsReceiptDto> findByPurchaseOrder(UUID purchaseOrderId) {
        return receiptRepository.findByPurchaseOrderIdOrderByReceivedAtDesc(purchaseOrderId)
                .stream().map(r -> toDto(r, receiptItemRepository.findByGoodsReceiptId(r.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public GoodsReceiptDto findById(UUID id) {
        PuGoodsReceiptEntity receipt = findEntity(id);
        return toDto(receipt, receiptItemRepository.findByGoodsReceiptId(id));
    }

    @Transactional
    public GoodsReceiptDto create(GoodsReceiptDto dto) {
        PuPurchaseOrderEntity order = purchaseOrderService.findEntity(dto.getPurchaseOrderId());
        if ("CANCELLED".equals(order.getStatus()))
            throw new BadRequestException("Cannot receive goods for a cancelled purchase order");

        PuGoodsReceiptEntity receipt = PuGoodsReceiptEntity.builder()
                .purchaseOrderId(dto.getPurchaseOrderId())
                .warehouseId(dto.getWarehouseId())
                .notes(dto.getNotes())
                .receivedAt(dto.getReceivedAt() != null ? dto.getReceivedAt() : OffsetDateTime.now())
                .build();
        PuGoodsReceiptEntity saved = receiptRepository.save(receipt);

        List<PuGoodsReceiptItemEntity> items = dto.getItems().stream().map(i -> {
            PuPurchaseItemEntity purchaseItem = purchaseItemRepository.findById(i.getPurchaseItemId())
                    .orElseThrow(() -> new NotFoundException("Purchase item not found"));

            BigDecimal pending = purchaseItem.getQuantity().subtract(purchaseItem.getReceivedQuantity());
            if (i.getReceivedQuantity().compareTo(pending) > 0)
                throw new BadRequestException("Received quantity exceeds pending quantity for item " + purchaseItem.getId());

            purchaseItem.setReceivedQuantity(purchaseItem.getReceivedQuantity().add(i.getReceivedQuantity()));
            purchaseItem.setUpdatedBy(securityUtil.getCurrentUserId());
            purchaseItemRepository.save(purchaseItem);

            long receivedQty = i.getReceivedQuantity().longValue();
            stockService.adjustAvailable(
                    StockAdjustDto.builder()
                            .variantId(purchaseItem.getVariantId())
                            .warehouseId(dto.getWarehouseId())
                            .quantity(receivedQty)
                            .notes("Goods receipt " + saved.getId())
                            .build(),
                    "PURCHASE_RECEIPT");
            stockService.adjustIncoming(purchaseItem.getVariantId(), dto.getWarehouseId(), -receivedQty);

            return receiptItemRepository.save(PuGoodsReceiptItemEntity.builder()
                    .goodsReceiptId(saved.getId())
                    .purchaseItemId(i.getPurchaseItemId())
                    .receivedQuantity(i.getReceivedQuantity())
                    .serialNumbers(i.getSerialNumbers())
                    .build());
        }).toList();

        updatePurchaseOrderStatus(order);
        autoCreateSupplierInvoice(order, saved.getId(), dto.getItems());

        return toDto(saved, items);
    }

    private void autoCreateSupplierInvoice(PuPurchaseOrderEntity order, UUID receiptId,
                                            List<GoodsReceiptItemDto> receiptItems) {
        try {
            BigDecimal receiptTotal = receiptItems.stream()
                    .map(i -> {
                        var purchaseItem = purchaseItemRepository.findById(i.getPurchaseItemId()).orElse(null);
                        if (purchaseItem == null) return BigDecimal.ZERO;
                        return purchaseItem.getUnitPrice().multiply(i.getReceivedQuantity());
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (receiptTotal.compareTo(BigDecimal.ZERO) <= 0) return;

            supplierInvoiceService.create(SupplierInvoiceDto.builder()
                    .purchaseOrderId(order.getId())
                    .invoiceNumber("AUTO-" + receiptId)
                    .amount(receiptTotal)
                    .build());
        } catch (Exception e) {
            // log silently — supplier invoice can be created manually if needed
        }
    }

    private void updatePurchaseOrderStatus(PuPurchaseOrderEntity order) {
        List<PuPurchaseItemEntity> items = purchaseItemRepository.findByPurchaseOrderId(order.getId());
        boolean allReceived = items.stream().allMatch(i -> i.getReceivedQuantity().compareTo(i.getQuantity()) >= 0);
        boolean anyReceived = items.stream().anyMatch(i -> i.getReceivedQuantity().compareTo(BigDecimal.ZERO) > 0);

        if (allReceived) {
            order.setStatus("RECEIVED");
        } else if (anyReceived) {
            order.setStatus("PARTIAL");
        }
        order.setUpdatedBy(securityUtil.getCurrentUserId());
        purchaseOrderRepository.save(order);
    }

    private PuGoodsReceiptEntity findEntity(UUID id) {
        return receiptRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Goods receipt not found"));
    }

    private GoodsReceiptDto toDto(PuGoodsReceiptEntity e, List<PuGoodsReceiptItemEntity> items) {
        return GoodsReceiptDto.builder()
                .id(e.getId())
                .purchaseOrderId(e.getPurchaseOrderId())
                .warehouseId(e.getWarehouseId())
                .notes(e.getNotes())
                .receivedAt(e.getReceivedAt())
                .createdAt(e.getCreatedAt())
                .createdBy(e.getCreatedBy())
                .items(items.stream().map(i -> GoodsReceiptItemDto.builder()
                        .id(i.getId())
                        .goodsReceiptId(i.getGoodsReceiptId())
                        .purchaseItemId(i.getPurchaseItemId())
                        .receivedQuantity(i.getReceivedQuantity())
                        .serialNumbers(i.getSerialNumbers())
                        .build()).toList())
                .build();
    }
}
