package com.codexly.module.billing.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.billing.dto.CreditNoteDto;
import com.codexly.module.billing.entity.BiCreditNoteEntity;
import com.codexly.module.billing.entity.BiInvoiceEntity;
import com.codexly.module.billing.repository.BiCreditNoteRepository;
import com.codexly.module.billing.repository.BiInvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreditNoteService {

    private final BiCreditNoteRepository creditNoteRepository;
    private final BiInvoiceRepository    invoiceRepository;
    private final SecurityUtil            securityUtil;

    @Transactional(readOnly = true)
    public List<CreditNoteDto> findByInvoice(UUID invoiceId) {
        return creditNoteRepository.findByInvoiceId(invoiceId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CreditNoteDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public CreditNoteDto create(CreditNoteDto dto) {
        BiInvoiceEntity invoice = invoiceRepository.findById(dto.getInvoiceId())
                .orElseThrow(() -> new NotFoundException("Invoice not found"));
        if (!"ACCEPTED".equals(invoice.getStatus()))
            throw new BadRequestException("Credit notes can only be created for accepted invoices");
        if (dto.getAmount().compareTo(invoice.getTotal()) > 0)
            throw new BadRequestException("Credit note amount cannot exceed invoice total");

        UUID actor = securityUtil.getCurrentUserId();
        String noteNumber = "NC-" + System.currentTimeMillis();

        BiCreditNoteEntity entity = BiCreditNoteEntity.builder()
                .invoiceId(dto.getInvoiceId())
                .noteNumber(noteNumber)
                .reason(dto.getReason())
                .amount(dto.getAmount())
                .status("DRAFT")
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(creditNoteRepository.save(entity));
    }

    @Transactional
    public CreditNoteDto updateStatus(UUID id, String status) {
        BiCreditNoteEntity entity = findEntity(id);
        if ("ACCEPTED".equals(entity.getStatus()) || "REJECTED".equals(entity.getStatus()))
            throw new BadRequestException("Credit note already finalized");
        entity.setStatus(status);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        if ("SENT".equals(status) && entity.getIssuedAt() == null)
            entity.setIssuedAt(OffsetDateTime.now());
        return toDto(creditNoteRepository.save(entity));
    }

    private BiCreditNoteEntity findEntity(UUID id) {
        return creditNoteRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Credit note not found"));
    }

    private CreditNoteDto toDto(BiCreditNoteEntity e) {
        return CreditNoteDto.builder()
                .id(e.getId())
                .invoiceId(e.getInvoiceId())
                .noteNumber(e.getNoteNumber())
                .reason(e.getReason())
                .amount(e.getAmount())
                .status(e.getStatus())
                .cufe(e.getCufe())
                .issuedAt(e.getIssuedAt())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
