package com.codexly.module.reporting.repository;

import com.codexly.module.reporting.entity.RpSnapshotEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface RpSnapshotRepository extends JpaRepository<RpSnapshotEntity, UUID> {

    List<RpSnapshotEntity> findByType(String type);

    List<RpSnapshotEntity> findByTypeAndPeriodFromGreaterThanEqualAndPeriodToLessThanEqual(
            String type, LocalDate from, LocalDate to);
}
