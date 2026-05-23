package com.codexly.module.inventory.repository;

import com.codexly.module.inventory.entity.InStockEntity;
import com.codexly.module.inventory.record.StockDetailRow;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InStockRepository extends JpaRepository<InStockEntity, UUID> {

    Optional<InStockEntity> findByVariantIdAndWarehouseId(UUID variantId, UUID warehouseId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM InStockEntity s WHERE s.variantId = :variantId AND s.warehouseId = :warehouseId")
    Optional<InStockEntity> findByVariantAndWarehouseForUpdate(
            @Param("variantId") UUID variantId,
            @Param("warehouseId") UUID warehouseId);

    @Query(value = """
            SELECT
                s.id                  AS stockId,
                s.variant_id          AS variantId,
                v.sku                 AS variantSku,
                v.name                AS variantName,
                s.warehouse_id        AS warehouseId,
                w.name                AS warehouseName,
                s.available_quantity  AS availableQuantity,
                s.reserved_quantity   AS reservedQuantity,
                s.incoming_quantity   AS incomingQuantity,
                s.damaged_quantity    AS damagedQuantity,
                s.returned_quantity   AS returnedQuantity,
                s.min_stock           AS minStock,
                s.purchase_price      AS purchasePrice,
                s.status              AS status
            FROM codexly.in_stock s
            JOIN codexly.ca_variants v   ON v.id = s.variant_id
            JOIN codexly.in_warehouses w ON w.id = s.warehouse_id
            WHERE s.warehouse_id = :warehouseId
            ORDER BY v.name
            """, nativeQuery = true)
    List<StockDetailRow> findDetailsByWarehouse(@Param("warehouseId") UUID warehouseId);

    @Query(value = """
            SELECT
                s.id                  AS stockId,
                s.variant_id          AS variantId,
                v.sku                 AS variantSku,
                v.name                AS variantName,
                s.warehouse_id        AS warehouseId,
                w.name                AS warehouseName,
                s.available_quantity  AS availableQuantity,
                s.reserved_quantity   AS reservedQuantity,
                s.incoming_quantity   AS incomingQuantity,
                s.damaged_quantity    AS damagedQuantity,
                s.returned_quantity   AS returnedQuantity,
                s.min_stock           AS minStock,
                s.purchase_price      AS purchasePrice,
                s.status              AS status
            FROM codexly.in_stock s
            JOIN codexly.ca_variants v   ON v.id = s.variant_id
            JOIN codexly.in_warehouses w ON w.id = s.warehouse_id
            WHERE s.variant_id = :variantId
            ORDER BY w.name
            """, nativeQuery = true)
    List<StockDetailRow> findDetailsByVariant(@Param("variantId") UUID variantId);

    @Query(value = """
            SELECT
                s.id                  AS stockId,
                s.variant_id          AS variantId,
                v.sku                 AS variantSku,
                v.name                AS variantName,
                s.warehouse_id        AS warehouseId,
                w.name                AS warehouseName,
                s.available_quantity  AS availableQuantity,
                s.reserved_quantity   AS reservedQuantity,
                s.incoming_quantity   AS incomingQuantity,
                s.damaged_quantity    AS damagedQuantity,
                s.returned_quantity   AS returnedQuantity,
                s.min_stock           AS minStock,
                s.purchase_price      AS purchasePrice,
                s.status              AS status
            FROM codexly.in_stock s
            JOIN codexly.ca_variants v   ON v.id = s.variant_id
            JOIN codexly.in_warehouses w ON w.id = s.warehouse_id
            WHERE v.product_id = :productId AND s.is_active = true
            ORDER BY v.name, w.name
            """, nativeQuery = true)
    List<StockDetailRow> findDetailsByProduct(@Param("productId") UUID productId);

    @Query(value = """
            SELECT
                s.id                  AS stockId,
                s.variant_id          AS variantId,
                v.sku                 AS variantSku,
                v.name                AS variantName,
                s.warehouse_id        AS warehouseId,
                w.name                AS warehouseName,
                s.available_quantity  AS availableQuantity,
                s.reserved_quantity   AS reservedQuantity,
                s.incoming_quantity   AS incomingQuantity,
                s.damaged_quantity    AS damagedQuantity,
                s.returned_quantity   AS returnedQuantity,
                s.min_stock           AS minStock,
                s.purchase_price      AS purchasePrice,
                s.status              AS status
            FROM codexly.in_stock s
            JOIN codexly.ca_variants v   ON v.id = s.variant_id
            JOIN codexly.in_warehouses w ON w.id = s.warehouse_id
            WHERE s.min_stock > 0
              AND s.available_quantity < s.min_stock
            ORDER BY (s.available_quantity - s.min_stock)
            """, nativeQuery = true)
    List<StockDetailRow> findBelowMinStock();
}
