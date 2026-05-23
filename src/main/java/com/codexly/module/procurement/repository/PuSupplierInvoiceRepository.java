package com.codexly.module.procurement.repository;

import com.codexly.module.procurement.entity.PuSupplierInvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface PuSupplierInvoiceRepository extends JpaRepository<PuSupplierInvoiceEntity, UUID> {
    List<PuSupplierInvoiceEntity> findByPurchaseOrderId(UUID purchaseOrderId);
    List<PuSupplierInvoiceEntity> findByStatus(String status);

    @Query(value = """
            SELECT COALESCE(SUM(i.amount), 0)
            FROM codexly.pu_supplier_invoices i
            WHERE i.purchase_order_id = :purchaseOrderId
              AND i.status != 'CANCELLED'
            """, nativeQuery = true)
    BigDecimal sumInvoicedAmount(@Param("purchaseOrderId") UUID purchaseOrderId);

    @Query(value = """
            SELECT COALESCE(SUM(ri.received_quantity * pi.unit_price), 0)
            FROM codexly.pu_goods_receipt_items ri
            JOIN codexly.pu_purchase_items pi ON pi.id = ri.purchase_item_id
            WHERE pi.purchase_order_id = :purchaseOrderId
            """, nativeQuery = true)
    BigDecimal sumReceivedValue(@Param("purchaseOrderId") UUID purchaseOrderId);
}
