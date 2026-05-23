package com.codexly.module.payment.repository;

import com.codexly.module.payment.entity.PaPaymentMethodEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PaPaymentMethodRepository extends JpaRepository<PaPaymentMethodEntity, UUID> {
    List<PaPaymentMethodEntity> findByIsActiveTrue();
    boolean existsByName(String name);
}
