package com.codexly.module.notification.repository;

import com.codexly.module.notification.entity.NoTemplateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NoTemplateRepository extends JpaRepository<NoTemplateEntity, UUID> {
    List<NoTemplateEntity> findByIsActiveTrue();
    List<NoTemplateEntity> findByTypeAndIsActiveTrue(String type);
    Optional<NoTemplateEntity> findByTypeAndChannel(String type, String channel);
    boolean existsByName(String name);
    boolean existsByTypeAndChannel(String type, String channel);
}
