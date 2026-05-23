package com.codexly.module.iam.repository;

import com.codexly.module.iam.entity.IaUserRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface IaUserRoleRepository extends JpaRepository<IaUserRoleEntity, UUID> {

    @Modifying
    @Query("DELETE FROM IaUserRoleEntity ur WHERE ur.userId = :userId")
    void deleteByUserId(@Param("userId") UUID userId);

    @Modifying
    @Query("DELETE FROM IaUserRoleEntity ur WHERE ur.userId = :userId AND ur.roleId = :roleId")
    void deleteByUserIdAndRoleId(@Param("userId") UUID userId, @Param("roleId") UUID roleId);
}
