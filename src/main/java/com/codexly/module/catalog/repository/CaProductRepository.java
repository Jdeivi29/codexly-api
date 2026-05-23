package com.codexly.module.catalog.repository;

import com.codexly.module.catalog.entity.CaProductEntity;
import com.codexly.module.catalog.record.ProductSummaryRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CaProductRepository extends JpaRepository<CaProductEntity, UUID> {

    boolean existsByName(String name);
    boolean existsBySlug(String slug);
    Optional<CaProductEntity> findBySlug(String slug);

    @Query(value = """
            SELECT
                p.id                  AS productId,
                p.name                AS name,
                p.slug                AS slug,
                p.sale_price          AS salePrice,
                p.discount_price      AS discountPrice,
                p.has_discount        AS hasDiscount,
                p.discount_percentage AS discountPercentage,
                p.commission          AS commission,
                p.is_active           AS isActive,
                b.name                AS brandName,
                s.name                AS supplierName,
                sc.name               AS subcategoryName,
                c.name                AS categoryName,
                (SELECT vi.url FROM ca_variant_images vi
                 JOIN ca_variants v ON v.id = vi.variant_id
                 WHERE v.product_id = p.id AND v.is_active = true AND vi.is_active = true
                 ORDER BY vi.sort_order ASC LIMIT 1) AS imageUrl,
                COALESCE((SELECT SUM(st.available_quantity)
                 FROM in_stock st
                 JOIN ca_variants v ON v.id = st.variant_id
                 WHERE v.product_id = p.id AND st.is_active = true), 0) AS totalStock
            FROM ca_products p
            LEFT JOIN ca_brands b       ON b.id = p.brand_id
            JOIN ca_suppliers s         ON s.id = p.supplier_id
            JOIN ca_subcategories sc    ON sc.id = p.subcategory_id
            JOIN ca_categories c        ON c.id = sc.category_id
            WHERE p.is_active = true
            ORDER BY p.name
            """, nativeQuery = true)
    List<ProductSummaryRow> findAllActive();

    @Query(value = """
            SELECT
                p.id                  AS productId,
                p.name                AS name,
                p.slug                AS slug,
                p.sale_price          AS salePrice,
                p.discount_price      AS discountPrice,
                p.has_discount        AS hasDiscount,
                p.discount_percentage AS discountPercentage,
                p.commission          AS commission,
                p.is_active           AS isActive,
                b.name                AS brandName,
                s.name                AS supplierName,
                sc.name               AS subcategoryName,
                c.name                AS categoryName,
                (SELECT vi.url FROM ca_variant_images vi
                 JOIN ca_variants v ON v.id = vi.variant_id
                 WHERE v.product_id = p.id AND v.is_active = true AND vi.is_active = true
                 ORDER BY vi.sort_order ASC LIMIT 1) AS imageUrl,
                COALESCE((SELECT SUM(st.available_quantity)
                 FROM in_stock st
                 JOIN ca_variants v ON v.id = st.variant_id
                 WHERE v.product_id = p.id AND st.is_active = true), 0) AS totalStock
            FROM ca_products p
            LEFT JOIN ca_brands b       ON b.id = p.brand_id
            JOIN ca_suppliers s         ON s.id = p.supplier_id
            JOIN ca_subcategories sc    ON sc.id = p.subcategory_id
            JOIN ca_categories c        ON c.id = sc.category_id
            WHERE sc.id = :subcategoryId AND p.is_active = true
            ORDER BY p.name
            """, nativeQuery = true)
    List<ProductSummaryRow> findBySubcategory(@Param("subcategoryId") UUID subcategoryId);
}
