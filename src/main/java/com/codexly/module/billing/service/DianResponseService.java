package com.codexly.module.billing.service;

import com.codexly.module.billing.dto.DianResponseDto;
import com.codexly.module.billing.entity.BiDianResponseEntity;
import com.codexly.module.billing.repository.BiDianResponseRepository;
import com.codexly.module.billing.repository.BiInvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DianResponseService {

    private final BiDianResponseRepository dianRepository;
    private final BiInvoiceRepository      invoiceRepository;

    @Transactional(readOnly = true)
    public List<DianResponseDto> findByInvoice(UUID invoiceId) {
        return dianRepository.findByReferenceIdAndReferenceType(invoiceId, "INVOICE")
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public DianResponseDto register(DianResponseDto dto) {
        BiDianResponseEntity entity = BiDianResponseEntity.builder()
                .referenceId(dto.getReferenceId())
                .referenceType(dto.getReferenceType())
                .statusCode(dto.getStatusCode())
                .message(dto.getMessage())
                .rawResponse(dto.getRawResponse())
                .build();
        BiDianResponseEntity saved = dianRepository.save(entity);

        // Update invoice status based on DIAN response
        if ("INVOICE".equals(dto.getReferenceType())) {
            invoiceRepository.findById(dto.getReferenceId()).ifPresent(invoice -> {
                if ("200".equals(dto.getStatusCode()) || "ACCEPTED".equals(dto.getStatusCode())) {
                    invoice.setStatus("ACCEPTED");
                    invoice.setCufe(dto.getMessage());
                } else {
                    invoice.setStatus("REJECTED");
                }
                invoiceRepository.save(invoice);
            });
        }

        return toDto(saved);
    }

    private DianResponseDto toDto(BiDianResponseEntity e) {
        return DianResponseDto.builder()
                .id(e.getId())
                .referenceId(e.getReferenceId())
                .referenceType(e.getReferenceType())
                .statusCode(e.getStatusCode())
                .message(e.getMessage())
                .rawResponse(e.getRawResponse())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
