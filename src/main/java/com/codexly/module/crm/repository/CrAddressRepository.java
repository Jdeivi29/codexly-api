package com.codexly.module.crm.repository;

import com.codexly.module.crm.entity.CrAddressEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CrAddressRepository extends JpaRepository<CrAddressEntity, UUID> {
    List<CrAddressEntity> findByCustomerId(UUID customerId);

    @Modifying
    @Query("UPDATE CrAddressEntity a SET a.isDefault = false WHERE a.customerId = :customerId")
    void clearDefaultByCustomerId(@Param("customerId") UUID customerId);
}
