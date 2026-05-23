package com.codexly.module.procurement.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.procurement.dto.SupplierInvoiceDto;
import com.codexly.module.procurement.entity.PuSupplierInvoiceEntity;
import com.codexly.module.procurement.repository.PuSupplierInvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupplierInvoiceService {

    private final PuSupplierInvoiceRepository invoiceRepository;
    private final SecurityUtil                securityUtil;

    @Transactional(readOnly = true)
    public List<SupplierInvoiceDto> findByPurchaseOrder(UUID purchaseOrderId) {
        return invoiceRepository.findByPurchaseOrderId(purchaseOrderId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<SupplierInvoiceDto> findByStatus(String status) {
        return invoiceRepository.findByStatus(status).stream().map(this::toDto).toList();
    }

    @Transactional
    public SupplierInvoiceDto create(SupplierInvoiceDto dto) {
        BigDecimal receivedValue   = invoiceRepository.sumReceivedValue(dto.getPurchaseOrderId());
        BigDecimal alreadyInvoiced = invoiceRepository.sumInvoicedAmount(dto.getPurchaseOrderId());
        BigDecimal maxInvoiceable  = receivedValue.subtract(alreadyInvoiced);

        if (dto.getAmount().compareTo(maxInvoiceable) > 0)
            throw new BadRequestException(
                    "Invoice amount " + dto.getAmount() +
                    " exceeds invoiceable value " + maxInvoiceable +
                    " (received=" + receivedValue + ", already invoiced=" + alreadyInvoiced + ")");

        PuSupplierInvoiceEntity entity = PuSupplierInvoiceEntity.builder()
                .purchaseOrderId(dto.getPurchaseOrderId())
                .invoiceNumber(dto.getInvoiceNumber())
                .amount(dto.getAmount())
                .dueDate(dto.getDueDate())
                .status("PENDING")
                .build();
        return toDto(invoiceRepository.save(entity));
    }

    @Transactional
    public SupplierInvoiceDto updateStatus(UUID id, String status) {
        PuSupplierInvoiceEntity entity = findEntity(id);
        if ("PAID".equals(entity.getStatus()))
            throw new BadRequestException("Invoice already paid");
        entity.setStatus(status);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(invoiceRepository.save(entity));
    }

    private PuSupplierInvoiceEntity findEntity(UUID id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Supplier invoice not found"));
    }

    private SupplierInvoiceDto toDto(PuSupplierInvoiceEntity e) {
        return SupplierInvoiceDto.builder()
                .id(e.getId())
                .purchaseOrderId(e.getPurchaseOrderId())
                .invoiceNumber(e.getInvoiceNumber())
                .amount(e.getAmount())
                .dueDate(e.getDueDate())
                .status(e.getStatus())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
