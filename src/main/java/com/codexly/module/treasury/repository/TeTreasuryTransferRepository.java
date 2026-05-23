package com.codexly.module.treasury.repository;

import com.codexly.module.treasury.entity.TeTreasuryTransferEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TeTreasuryTransferRepository extends JpaRepository<TeTreasuryTransferEntity, UUID> {
    List<TeTreasuryTransferEntity> findByFromAccountIdOrToAccountIdOrderByCreatedAtDesc(UUID fromAccountId, UUID toAccountId);
    List<TeTreasuryTransferEntity> findByFromRegisterIdOrToRegisterIdOrderByCreatedAtDesc(UUID fromRegisterId, UUID toRegisterId);
}
