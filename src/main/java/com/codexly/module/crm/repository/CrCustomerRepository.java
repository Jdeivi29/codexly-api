package com.codexly.module.crm.repository;

import com.codexly.module.crm.entity.CrCustomerEntity;
import com.codexly.module.crm.record.CustomerSummaryRow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CrCustomerRepository extends JpaRepository<CrCustomerEntity, UUID> {

    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    boolean existsByDocumentNumber(String documentNumber);
    Optional<CrCustomerEntity> findByEmail(String email);
    Optional<CrCustomerEntity> findByUserId(UUID userId);

    @Query(value = """
            SELECT
                c.id            AS customerId,
                c.first_name    AS firstName,
                c.last_name     AS lastName,
                c.email         AS email,
                c.phone         AS phone,
                c.segment       AS segment,
                c.total_orders  AS totalOrders,
                c.total_spent   AS totalSpent,
                c.last_order_at AS lastOrderAt,
                c.is_active     AS isActive
            FROM cr_customers c
            WHERE c.is_active = true
            ORDER BY c.last_name, c.first_name
            """, nativeQuery = true)
    Page<CustomerSummaryRow> findAllActive(Pageable pageable);

    @Query(value = """
            SELECT
                c.id            AS customerId,
                c.first_name    AS firstName,
                c.last_name     AS lastName,
                c.email         AS email,
                c.phone         AS phone,
                c.segment       AS segment,
                c.total_orders  AS totalOrders,
                c.total_spent   AS totalSpent,
                c.last_order_at AS lastOrderAt,
                c.is_active     AS isActive
            FROM cr_customers c
            WHERE c.segment = :segment AND c.is_active = true
            ORDER BY c.total_spent DESC
            """,
            countQuery = "SELECT COUNT(*) FROM cr_customers c WHERE c.segment = :segment AND c.is_active = true",
            nativeQuery = true)
    Page<CustomerSummaryRow> findBySegment(@Param("segment") String segment, Pageable pageable);
}
