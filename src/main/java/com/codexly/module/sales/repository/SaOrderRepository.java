package com.codexly.module.sales.repository;

import com.codexly.module.sales.entity.SaOrderEntity;
import com.codexly.module.sales.record.OrderSummaryRow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface SaOrderRepository extends JpaRepository<SaOrderEntity, UUID> {

    @Query(value = """
            SELECT o.id AS orderId, o.customer_id AS customerId,
                   CONCAT(c.first_name, ' ', c.last_name) AS customerName,
                   o.seller_id AS sellerId, o.status, o.payment_status AS paymentStatus,
                   o.shipment_status AS shipmentStatus, o.source, o.total, o.created_at AS createdAt
            FROM codexly.sa_orders o
            JOIN codexly.cr_customers c ON c.id = o.customer_id
            WHERE o.is_active = TRUE
            ORDER BY o.created_at DESC
            """,
            countQuery = "SELECT COUNT(*) FROM codexly.sa_orders o WHERE o.is_active = TRUE",
            nativeQuery = true)
    Page<OrderSummaryRow> findAllActive(Pageable pageable);

    @Query(value = """
            SELECT o.id AS orderId, o.customer_id AS customerId,
                   CONCAT(c.first_name, ' ', c.last_name) AS customerName,
                   o.seller_id AS sellerId, o.status, o.payment_status AS paymentStatus,
                   o.shipment_status AS shipmentStatus, o.source, o.total, o.created_at AS createdAt
            FROM codexly.sa_orders o
            JOIN codexly.cr_customers c ON c.id = o.customer_id
            WHERE o.customer_id = :customerId AND o.is_active = TRUE
            ORDER BY o.created_at DESC
            """,
            countQuery = "SELECT COUNT(*) FROM codexly.sa_orders o WHERE o.customer_id = :customerId AND o.is_active = TRUE",
            nativeQuery = true)
    Page<OrderSummaryRow> findByCustomerId(UUID customerId, Pageable pageable);

    @Query(value = """
            SELECT o.id AS orderId, o.customer_id AS customerId,
                   CONCAT(c.first_name, ' ', c.last_name) AS customerName,
                   o.seller_id AS sellerId, o.status, o.payment_status AS paymentStatus,
                   o.shipment_status AS shipmentStatus, o.source, o.total, o.created_at AS createdAt
            FROM codexly.sa_orders o
            JOIN codexly.cr_customers c ON c.id = o.customer_id
            WHERE o.status = :status AND o.is_active = TRUE
            ORDER BY o.created_at DESC
            """,
            countQuery = "SELECT COUNT(*) FROM codexly.sa_orders o WHERE o.status = :status AND o.is_active = TRUE",
            nativeQuery = true)
    Page<OrderSummaryRow> findByStatus(String status, Pageable pageable);

    @Query(value = """
            SELECT COALESCE(SUM(o.total), 0)
            FROM codexly.sa_orders o
            WHERE o.status = 'COMPLETED'
              AND o.is_active = TRUE
              AND DATE(o.created_at) = :date
            """, nativeQuery = true)
    BigDecimal sumDailySales(@Param("date") LocalDate date);

    @Query(value = """
            SELECT COUNT(*)
            FROM codexly.sa_orders o
            WHERE o.status = 'COMPLETED'
              AND o.is_active = TRUE
              AND DATE(o.created_at) = :date
            """, nativeQuery = true)
    Long countDailyOrders(@Param("date") LocalDate date);

    @Query(value = """
            SELECT COALESCE(SUM(oi.sale_price * oi.quantity - oi.purchase_price * oi.quantity), 0)
            FROM codexly.sa_order_items oi
            JOIN codexly.sa_orders o ON o.id = oi.order_id
            WHERE o.status = 'COMPLETED'
              AND o.is_active = TRUE
              AND DATE(o.created_at) = :date
            """, nativeQuery = true)
    BigDecimal sumDailyMargin(@Param("date") LocalDate date);

    @Query(value = """
            SELECT COUNT(*)
            FROM codexly.sa_orders o
            WHERE o.status = 'CANCELLED'
              AND o.is_active = TRUE
              AND DATE(o.created_at) = :date
            """, nativeQuery = true)
    Long countDailyCancellations(@Param("date") LocalDate date);
}
