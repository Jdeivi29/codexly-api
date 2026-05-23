package com.codexly.module.catalog.repository;

import com.codexly.module.catalog.entity.CaVariantEntity;
import com.codexly.module.catalog.record.VariantDetailRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CaVariantRepository extends JpaRepository<CaVariantEntity, UUID> {
    boolean existsBySku(String sku);
    boolean existsByBarcode(String barcode);
    List<CaVariantEntity> findByProductId(UUID productId);

    @Query(value = """
            SELECT
                v.id            AS variantId,
                v.sku           AS sku,
                v.barcode       AS barcode,
                v.name          AS name,
                v.sale_price    AS salePrice,
                v.cost_price    AS costPrice,
                v.is_active     AS isActive,
                st.name         AS specTypeName,
                so.value        AS specOptionValue
            FROM ca_variants v
            LEFT JOIN ca_variant_spec_options vso ON vso.variant_id = v.id
            LEFT JOIN ca_spec_options so          ON so.id = vso.spec_option_id
            LEFT JOIN ca_spec_types st            ON st.id = so.spec_type_id
            WHERE v.product_id = :productId
            ORDER BY v.name, st.name
            """, nativeQuery = true)
    List<VariantDetailRow> findDetailsByProductId(@Param("productId") UUID productId);
}
