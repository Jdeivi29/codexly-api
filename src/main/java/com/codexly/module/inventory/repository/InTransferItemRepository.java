package com.codexly.module.inventory.repository;

import com.codexly.module.inventory.entity.InTransferItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface InTransferItemRepository extends JpaRepository<InTransferItemEntity, UUID> {
    List<InTransferItemEntity> findByTransferId(UUID transferId);

    @Modifying
    @Query("DELETE FROM InTransferItemEntity i WHERE i.transferId = :transferId")
    void deleteByTransferId(@Param("transferId") UUID transferId);
}
