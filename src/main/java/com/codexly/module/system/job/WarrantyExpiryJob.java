package com.codexly.module.system.job;

import com.codexly.config.JobProperties;
import com.codexly.module.returns.entity.ReWarrantyEntity;
import com.codexly.module.returns.repository.ReWarrantyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class WarrantyExpiryJob {

    private final ReWarrantyRepository warrantyRepository;
    private final JobProperties        jobProperties;

    @Scheduled(cron = "#{@jobProperties.warrantyExpiryCron}")
    @Transactional
    public void expireOverdueWarranties() {
        List<ReWarrantyEntity> expired = warrantyRepository.findByStatusAndExpiresAtBefore("ACTIVE", LocalDate.now());
        expired.forEach(w -> w.setStatus("EXPIRED"));
        warrantyRepository.saveAll(expired);
        log.info("Expired {} warranties", expired.size());
    }
}
