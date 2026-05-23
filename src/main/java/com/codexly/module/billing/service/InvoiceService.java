package com.codexly.module.billing.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.billing.dto.InvoiceDto;
import com.codexly.module.billing.dto.InvoiceItemDto;
import com.codexly.module.billing.entity.BiInvoiceEntity;
import com.codexly.module.billing.entity.BiInvoiceItemEntity;
import com.codexly.module.billing.entity.BiResolutionEntity;
import com.codexly.module.billing.repository.BiInvoiceItemRepository;
import com.codexly.module.billing.repository.BiInvoiceRepository;
import com.codexly.module.billing.repository.BiResolutionRepository;
import com.codexly.common.dto.PageDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final BiInvoiceRepository     invoiceRepository;
    private final BiInvoiceItemRepository itemRepository;
    private final BiResolutionRepository  resolutionRepository;
    private final SecurityUtil             securityUtil;

    @Transactional(readOnly = true)
    public InvoiceDto findByOrder(UUID orderId) {
        BiInvoiceEntity entity = invoiceRepository.findByOrderId(orderId)
                .orElseThrow(() -> new NotFoundException("Invoice not found for order"));
        return toDtoWithItems(entity);
    }

    @Transactional(readOnly = true)
    public PageDto<InvoiceDto> findByStatus(String status, int page, int size) {
        var pg = invoiceRepository.findByStatus(status, PageRequest.of(page, size));
        return PageDto.<InvoiceDto>builder()
                .content(pg.getContent().stream().map(this::toDto).toList())
                .page(pg.getNumber()).size(pg.getSize())
                .totalElements(pg.getTotalElements()).totalPages(pg.getTotalPages()).last(pg.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public InvoiceDto findById(UUID id) {
        return toDtoWithItems(findEntity(id));
    }

    @Transactional
    public InvoiceDto create(InvoiceDto dto) {
        BiResolutionEntity resolution = resolutionRepository.findActiveAvailable()
                .orElseThrow(() -> new BadRequestException("No active resolution available"));

        String invoiceNumber = (resolution.getPrefix() != null ? resolution.getPrefix() : "")
                + resolution.getCurrentNumber();
        resolution.setCurrentNumber(resolution.getCurrentNumber() + 1);
        if (resolution.getCurrentNumber() > resolution.getToNumber())
            resolution.setIsActive(false);
        resolutionRepository.save(resolution);

        UUID actor = securityUtil.getCurrentUserId();
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;

        if (dto.getItems() != null) {
            for (InvoiceItemDto item : dto.getItems()) {
                BigDecimal itemSubtotal = item.getUnitPrice().multiply(item.getQuantity());
                BigDecimal itemTax = itemSubtotal.multiply(item.getTaxRate()).divide(BigDecimal.valueOf(100));
                subtotal = subtotal.add(itemSubtotal);
                tax = tax.add(itemTax);
            }
        }

        BiInvoiceEntity entity = BiInvoiceEntity.builder()
                .orderId(dto.getOrderId())
                .resolutionId(resolution.getId())
                .invoiceNumber(invoiceNumber)
                .status("DRAFT")
                .subtotal(subtotal)
                .tax(tax)
                .total(subtotal.add(tax))
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        BiInvoiceEntity saved = invoiceRepository.save(entity);

        if (dto.getItems() != null) {
            for (InvoiceItemDto itemDto : dto.getItems()) {
                BigDecimal itemSubtotal = itemDto.getUnitPrice().multiply(itemDto.getQuantity());
                BigDecimal itemTax = itemSubtotal.multiply(itemDto.getTaxRate()).divide(BigDecimal.valueOf(100));
                BiInvoiceItemEntity item = BiInvoiceItemEntity.builder()
                        .invoiceId(saved.getId())
                        .description(itemDto.getDescription())
                        .quantity(itemDto.getQuantity())
                        .unitPrice(itemDto.getUnitPrice())
                        .taxRate(itemDto.getTaxRate())
                        .subtotal(itemSubtotal)
                        .taxAmount(itemTax)
                        .total(itemSubtotal.add(itemTax))
                        .build();
                itemRepository.save(item);
            }
        }

        return toDtoWithItems(saved);
    }

    @Transactional
    public InvoiceDto updateStatus(UUID id, String status) {
        BiInvoiceEntity entity = findEntity(id);
        if ("CANCELLED".equals(entity.getStatus()))
            throw new BadRequestException("Invoice already cancelled");
        entity.setStatus(status);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        if ("SENT".equals(status) && entity.getIssuedAt() == null)
            entity.setIssuedAt(OffsetDateTime.now());
        return toDto(invoiceRepository.save(entity));
    }

    @Transactional
    public InvoiceDto applyPayment(UUID id, BigDecimal amount) {
        BiInvoiceEntity entity = findEntity(id);
        if ("CANCELLED".equals(entity.getStatus()))
            throw new BadRequestException("Cannot apply payment to cancelled invoice");
        if (amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new BadRequestException("Payment amount must be positive");

        BigDecimal newPaid   = entity.getPaidAmount().add(amount);
        BigDecimal newBalance = entity.getTotal().subtract(newPaid);

        if (newPaid.compareTo(entity.getTotal()) > 0)
            throw new BadRequestException("Payment exceeds invoice total");

        entity.setPaidAmount(newPaid);
        entity.setBalanceDue(newBalance.max(BigDecimal.ZERO));
        if (newBalance.compareTo(BigDecimal.ZERO) <= 0)
            entity.setStatus("PAID");
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(invoiceRepository.save(entity));
    }

    private BiInvoiceEntity findEntity(UUID id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Invoice not found"));
    }

    private InvoiceDto toDtoWithItems(BiInvoiceEntity e) {
        InvoiceDto dto = toDto(e);
        dto.setItems(itemRepository.findByInvoiceId(e.getId()).stream().map(this::toItemDto).toList());
        return dto;
    }

    private InvoiceDto toDto(BiInvoiceEntity e) {
        return InvoiceDto.builder()
                .id(e.getId())
                .orderId(e.getOrderId())
                .resolutionId(e.getResolutionId())
                .invoiceNumber(e.getInvoiceNumber())
                .cufe(e.getCufe())
                .status(e.getStatus())
                .subtotal(e.getSubtotal())
                .tax(e.getTax())
                .total(e.getTotal())
                .pdfUrl(e.getPdfUrl())
                .issuedAt(e.getIssuedAt())
                .paidAmount(e.getPaidAmount())
                .balanceDue(e.getBalanceDue())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private InvoiceItemDto toItemDto(BiInvoiceItemEntity e) {
        return InvoiceItemDto.builder()
                .id(e.getId())
                .invoiceId(e.getInvoiceId())
                .description(e.getDescription())
                .quantity(e.getQuantity())
                .unitPrice(e.getUnitPrice())
                .taxRate(e.getTaxRate())
                .subtotal(e.getSubtotal())
                .taxAmount(e.getTaxAmount())
                .total(e.getTotal())
                .build();
    }
}
