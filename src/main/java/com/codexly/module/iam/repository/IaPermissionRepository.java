package com.codexly.module.iam.repository;

import com.codexly.module.iam.entity.IaPermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface IaPermissionRepository extends JpaRepository<IaPermissionEntity, UUID> {

    List<IaPermissionEntity> findByRoleId(UUID roleId);

    @Modifying
    @Query("DELETE FROM IaPermissionEntity p WHERE p.roleId = :roleId")
    void deleteByRoleId(@Param("roleId") UUID roleId);
}
