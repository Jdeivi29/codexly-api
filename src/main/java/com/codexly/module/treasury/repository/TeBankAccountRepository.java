package com.codexly.module.treasury.repository;

import com.codexly.module.treasury.entity.TeBankAccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TeBankAccountRepository extends JpaRepository<TeBankAccountEntity, UUID> {
    List<TeBankAccountEntity> findByIsActiveTrue();
    boolean existsByAccountNumber(String accountNumber);
}
