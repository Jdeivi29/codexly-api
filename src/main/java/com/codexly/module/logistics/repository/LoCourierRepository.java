package com.codexly.module.logistics.repository;

import com.codexly.module.logistics.entity.LoCourierEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LoCourierRepository extends JpaRepository<LoCourierEntity, UUID> {

    List<LoCourierEntity> findByIsActiveTrue();
}
