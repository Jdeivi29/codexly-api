package com.codexly.module.payment.service;

import com.codexly.common.event.RefundApprovedEvent;
import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.payment.dto.RefundDto;
import com.codexly.module.payment.entity.PaRefundEntity;
import com.codexly.module.payment.entity.PaTransactionEntity;
import com.codexly.module.payment.repository.PaRefundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefundService {

    private final PaRefundRepository     refundRepository;
    private final TransactionService     transactionService;
    private final ApplicationEventPublisher eventPublisher;
    private final SecurityUtil           securityUtil;

    @Transactional(readOnly = true)
    public List<RefundDto> findByOrder(UUID orderId) {
        return refundRepository.findByOrderId(orderId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<RefundDto> findByTransaction(UUID transactionId) {
        return refundRepository.findByTransactionId(transactionId).stream().map(this::toDto).toList();
    }

    @Transactional
    public RefundDto create(RefundDto dto) {
        PaTransactionEntity transaction = transactionService.findEntity(dto.getTransactionId());

        if (!"COMPLETED".equals(transaction.getStatus()))
            throw new BadRequestException("Can only refund completed transactions");

        if (dto.getAmount().compareTo(transaction.getAmount()) > 0)
            throw new BadRequestException("Refund amount exceeds transaction amount");

        PaRefundEntity entity = PaRefundEntity.builder()
                .transactionId(dto.getTransactionId())
                .orderId(transaction.getOrderId())
                .amount(dto.getAmount())
                .reason(dto.getReason())
                .status("PENDING")
                .build();
        return toDto(refundRepository.save(entity));
    }

    @Transactional
    public RefundDto updateStatus(UUID id, String status) {
        PaRefundEntity entity = findEntity(id);
        if (!"PENDING".equals(entity.getStatus()))
            throw new BadRequestException("Refund already processed");
        entity.setStatus(status);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        RefundDto result = toDto(refundRepository.save(entity));
        if ("APPROVED".equals(status)) {
            eventPublisher.publishEvent(
                    new RefundApprovedEvent(entity.getId(), entity.getOrderId(),
                            entity.getTransactionId(), entity.getAmount()));
        }
        return result;
    }

    private PaRefundEntity findEntity(UUID id) {
        return refundRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Refund not found"));
    }

    private RefundDto toDto(PaRefundEntity e) {
        return RefundDto.builder()
                .id(e.getId())
                .transactionId(e.getTransactionId())
                .orderId(e.getOrderId())
                .amount(e.getAmount())
                .reason(e.getReason())
                .status(e.getStatus())
                .createdAt(e.getCreatedAt())
                .createdBy(e.getCreatedBy())
                .build();
    }
}
