package com.codexly.module.reporting.repository;

import com.codexly.module.reporting.entity.RpKpiMetricEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface RpKpiMetricRepository extends JpaRepository<RpKpiMetricEntity, UUID> {

    List<RpKpiMetricEntity> findByName(String name);

    List<RpKpiMetricEntity> findByNameAndPeriodFromGreaterThanEqualAndPeriodToLessThanEqual(
            String name, LocalDate from, LocalDate to);

    List<RpKpiMetricEntity> findByPeriodFromGreaterThanEqualAndPeriodToLessThanEqual(
            LocalDate from, LocalDate to);
}
