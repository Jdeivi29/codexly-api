package com.codexly.module.iam.repository;

import com.codexly.module.iam.entity.IaStaffEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface IaStaffRepository extends JpaRepository<IaStaffEntity, UUID> {

    boolean existsByEmail(String email);

    Optional<IaStaffEntity> findByEmail(String email);
}
