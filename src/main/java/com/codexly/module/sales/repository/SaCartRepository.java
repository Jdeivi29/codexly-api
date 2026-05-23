package com.codexly.module.sales.repository;

import com.codexly.module.sales.entity.SaCartEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SaCartRepository extends JpaRepository<SaCartEntity, UUID> {
    Optional<SaCartEntity> findByCustomerId(UUID customerId);
}
