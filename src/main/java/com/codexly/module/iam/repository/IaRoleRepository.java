package com.codexly.module.iam.repository;

import com.codexly.module.iam.entity.IaRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface IaRoleRepository extends JpaRepository<IaRoleEntity, UUID> {

    boolean existsByName(String name);

    Optional<IaRoleEntity> findByName(String name);
}
