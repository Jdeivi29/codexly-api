package com.codexly.module.billing.repository;

import com.codexly.module.billing.entity.BiDianResponseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BiDianResponseRepository extends JpaRepository<BiDianResponseEntity, UUID> {

    List<BiDianResponseEntity> findByReferenceIdAndReferenceType(UUID referenceId, String referenceType);
}
