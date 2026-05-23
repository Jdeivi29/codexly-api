package com.codexly.module.catalog.repository;

import com.codexly.module.catalog.entity.CaProductSpecTypeEntity;
import com.codexly.module.catalog.record.ProductSpecRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CaProductSpecTypeRepository extends JpaRepository<CaProductSpecTypeEntity, UUID> {
    List<CaProductSpecTypeEntity> findByProductId(UUID productId);
    boolean existsByProductIdAndSpecTypeId(UUID productId, UUID specTypeId);

    @Modifying
    @Query("DELETE FROM CaProductSpecTypeEntity p WHERE p.productId = :productId")
    void deleteByProductId(@Param("productId") UUID productId);

    @Query(value = """
            SELECT
                st.id    AS specTypeId,
                st.name  AS specTypeName,
                st.unit  AS unit,
                so.value AS specOptionValue
            FROM ca_product_spec_types pst
            JOIN ca_spec_types st         ON st.id = pst.spec_type_id
            JOIN ca_product_spec_options pso ON pso.product_id = pst.product_id
            JOIN ca_spec_options so        ON so.id = pso.spec_option_id
                                          AND so.spec_type_id = st.id
            WHERE pst.product_id = :productId
            ORDER BY st.name, so.value
            """, nativeQuery = true)
    List<ProductSpecRow> findSpecsByProductId(@Param("productId") UUID productId);
}
