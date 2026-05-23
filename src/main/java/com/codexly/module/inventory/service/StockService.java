package com.codexly.module.inventory.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.inventory.dto.StockAdjustDto;
import com.codexly.module.inventory.dto.StockDto;
import com.codexly.module.inventory.entity.InStockEntity;
import com.codexly.module.inventory.entity.InStockMovementEntity;
import com.codexly.module.inventory.record.StockDetailRow;
import com.codexly.module.inventory.repository.InStockMovementRepository;
import com.codexly.module.inventory.repository.InStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StockService {

    private final InStockRepository         stockRepository;
    private final InStockMovementRepository movementRepository;
    private final SecurityUtil              securityUtil;

    @Transactional(readOnly = true)
    public List<StockDto> findByWarehouse(UUID warehouseId) {
        return stockRepository.findDetailsByWarehouse(warehouseId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<StockDto> findByVariant(UUID variantId) {
        return stockRepository.findDetailsByVariant(variantId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<StockDto> findBelowMinStock() {
        return stockRepository.findBelowMinStock().stream().map(this::toDto).toList();
    }

    @Transactional
    public StockDto initStock(UUID variantId, UUID warehouseId, Long purchasePrice) {
        if (stockRepository.findByVariantIdAndWarehouseId(variantId, warehouseId).isPresent())
            throw new BadRequestException("Stock already exists for this variant/warehouse combination");

        InStockEntity entity = InStockEntity.builder()
                .variantId(variantId)
                .warehouseId(warehouseId)
                .availableQuantity(0L)
                .reservedQuantity(0L)
                .incomingQuantity(0L)
                .damagedQuantity(0L)
                .returnedQuantity(0L)
                .minStock(0L)
                .purchasePrice(purchasePrice != null ? purchasePrice : 0L)
                .status("AVAILABLE")
                .version(0L)
                .build();
        return toDto(stockRepository.findDetailsByVariant(stockRepository.save(entity).getVariantId()).getFirst());
    }

    @Transactional
    public StockDto setMinStock(UUID variantId, UUID warehouseId, Long minStock) {
        InStockEntity stock = stockRepository.findByVariantIdAndWarehouseId(variantId, warehouseId)
                .orElseThrow(() -> new NotFoundException("Stock not found"));
        stock.setMinStock(minStock);
        stockRepository.save(stock);
        return toDto(stockRepository.findDetailsByVariant(variantId).stream()
                .filter(r -> r.getWarehouseId().equals(warehouseId)).findFirst()
                .orElseThrow());
    }

    @Transactional(readOnly = true)
    public long getAvailable(UUID variantId, UUID warehouseId) {
        return stockRepository.findByVariantIdAndWarehouseId(variantId, warehouseId)
                .map(InStockEntity::getAvailableQuantity)
                .orElse(0L);
    }

    @Transactional
    public void reserveStock(StockAdjustDto dto) {
        InStockEntity stock = stockRepository
                .findByVariantAndWarehouseForUpdate(dto.getVariantId(), dto.getWarehouseId())
                .orElseThrow(() -> new NotFoundException("Stock not found"));

        if (stock.getAvailableQuantity() < dto.getQuantity())
            throw new BadRequestException("Insufficient stock for variant " + dto.getVariantId());

        stock.setAvailableQuantity(stock.getAvailableQuantity() - dto.getQuantity());
        stock.setReservedQuantity(stock.getReservedQuantity() + dto.getQuantity());
        stockRepository.save(stock);

        movementRepository.save(InStockMovementEntity.builder()
                .stockId(stock.getId())
                .variantId(dto.getVariantId())
                .warehouseId(dto.getWarehouseId())
                .type("RESERVED")
                .quantity(dto.getQuantity())
                .notes(dto.getNotes())
                .build());
    }

    @Transactional
    public void releaseStock(StockAdjustDto dto) {
        InStockEntity stock = stockRepository
                .findByVariantAndWarehouseForUpdate(dto.getVariantId(), dto.getWarehouseId())
                .orElseThrow(() -> new NotFoundException("Stock not found"));

        long release = Math.min(dto.getQuantity(), stock.getReservedQuantity());
        stock.setReservedQuantity(stock.getReservedQuantity() - release);
        stock.setAvailableQuantity(stock.getAvailableQuantity() + release);
        stockRepository.save(stock);

        movementRepository.save(InStockMovementEntity.builder()
                .stockId(stock.getId())
                .variantId(dto.getVariantId())
                .warehouseId(dto.getWarehouseId())
                .type("RELEASE")
                .quantity(release)
                .notes(dto.getNotes())
                .build());
    }

    @Transactional
    public void confirmStock(StockAdjustDto dto) {
        InStockEntity stock = stockRepository
                .findByVariantAndWarehouseForUpdate(dto.getVariantId(), dto.getWarehouseId())
                .orElseThrow(() -> new NotFoundException("Stock not found"));

        long confirm = Math.min(dto.getQuantity(), stock.getReservedQuantity());
        stock.setReservedQuantity(stock.getReservedQuantity() - confirm);
        stockRepository.save(stock);

        movementRepository.save(InStockMovementEntity.builder()
                .stockId(stock.getId())
                .variantId(dto.getVariantId())
                .warehouseId(dto.getWarehouseId())
                .type("SOLD")
                .quantity(confirm)
                .notes(dto.getNotes())
                .build());
    }

    @Transactional
    public void incrementDamaged(UUID variantId, UUID warehouseId, long qty, String notes) {
        InStockEntity stock = stockRepository
                .findByVariantAndWarehouseForUpdate(variantId, warehouseId)
                .orElseThrow(() -> new NotFoundException("Stock not found"));
        stock.setDamagedQuantity(stock.getDamagedQuantity() + qty);
        stockRepository.save(stock);
        movementRepository.save(InStockMovementEntity.builder()
                .stockId(stock.getId())
                .variantId(variantId)
                .warehouseId(warehouseId)
                .type("SCRAP")
                .quantity(qty)
                .notes(notes)
                .build());
    }

    @Transactional
    public void incrementReturned(UUID variantId, UUID warehouseId, long qty, String notes) {
        InStockEntity stock = stockRepository
                .findByVariantAndWarehouseForUpdate(variantId, warehouseId)
                .orElseThrow(() -> new NotFoundException("Stock not found"));
        stock.setReturnedQuantity(stock.getReturnedQuantity() + qty);
        stockRepository.save(stock);
        movementRepository.save(InStockMovementEntity.builder()
                .stockId(stock.getId())
                .variantId(variantId)
                .warehouseId(warehouseId)
                .type("REFURBISH")
                .quantity(qty)
                .notes(notes)
                .build());
    }

    @Transactional
    public void adjustIncoming(UUID variantId, UUID warehouseId, long delta) {
        stockRepository.findByVariantAndWarehouseForUpdate(variantId, warehouseId).ifPresent(stock -> {
            long newVal = stock.getIncomingQuantity() + delta;
            stock.setIncomingQuantity(Math.max(0, newVal));
            stockRepository.save(stock);
        });
    }

    @Transactional
    public void adjustAvailable(StockAdjustDto dto, String movementType) {
        InStockEntity stock = stockRepository
                .findByVariantAndWarehouseForUpdate(dto.getVariantId(), dto.getWarehouseId())
                .orElseThrow(() -> new NotFoundException("Stock not found"));

        long newQty = stock.getAvailableQuantity() + dto.getQuantity();
        if (newQty < 0) throw new BadRequestException("Insufficient stock");

        stock.setAvailableQuantity(newQty);
        stockRepository.save(stock);

        movementRepository.save(InStockMovementEntity.builder()
                .stockId(stock.getId())
                .variantId(dto.getVariantId())
                .warehouseId(dto.getWarehouseId())
                .type(movementType)
                .quantity(dto.getQuantity())
                .notes(dto.getNotes())
                .build());
    }

    private StockDto toDto(StockDetailRow r) {
        return StockDto.builder()
                .stockId(r.getStockId())
                .variantId(r.getVariantId())
                .variantSku(r.getVariantSku())
                .variantName(r.getVariantName())
                .warehouseId(r.getWarehouseId())
                .warehouseName(r.getWarehouseName())
                .availableQuantity(r.getAvailableQuantity())
                .reservedQuantity(r.getReservedQuantity())
                .incomingQuantity(r.getIncomingQuantity())
                .damagedQuantity(r.getDamagedQuantity())
                .returnedQuantity(r.getReturnedQuantity())
                .minStock(r.getMinStock())
                .purchasePrice(r.getPurchasePrice())
                .status(r.getStatus())
                .belowMinStock(r.getMinStock() > 0 && r.getAvailableQuantity() < r.getMinStock())
                .build();
    }
}
