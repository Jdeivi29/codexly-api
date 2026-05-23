package com.codexly.module.sales.repository;

import com.codexly.module.sales.entity.SaQuoteItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SaQuoteItemRepository extends JpaRepository<SaQuoteItemEntity, UUID> {
    List<SaQuoteItemEntity> findByQuoteId(UUID quoteId);
}
