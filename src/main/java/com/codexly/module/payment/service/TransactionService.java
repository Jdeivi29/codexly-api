package com.codexly.module.payment.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.payment.dto.TransactionDto;
import com.codexly.module.payment.entity.PaTransactionEntity;
import com.codexly.module.payment.repository.PaTransactionRepository;
import com.codexly.module.sales.entity.SaOrderEntity;
import com.codexly.module.sales.repository.SaOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final PaTransactionRepository transactionRepository;
    private final SaOrderRepository       orderRepository;
    private final SecurityUtil            securityUtil;

    @Transactional(readOnly = true)
    public List<TransactionDto> findByOrder(UUID orderId) {
        return transactionRepository.findByOrderIdOrderByCreatedAtDesc(orderId)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public TransactionDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public TransactionDto create(TransactionDto dto) {
        if (transactionRepository.existsByTransactionNumber(dto.getTransactionNumber()))
            throw new ConflictException("Transaction number already exists");

        SaOrderEntity order = orderRepository.findById(dto.getOrderId())
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if ("CANCELLED".equals(order.getStatus()))
            throw new BadRequestException("Cannot register payment for a cancelled order");

        PaTransactionEntity entity = PaTransactionEntity.builder()
                .orderId(dto.getOrderId())
                .paymentMethodId(dto.getPaymentMethodId())
                .transactionNumber(dto.getTransactionNumber())
                .type(dto.getType() != null ? dto.getType() : "PAYMENT")
                .amount(dto.getAmount())
                .status("PENDING")
                .notes(dto.getNotes())
                .build();
        return toDto(transactionRepository.save(entity));
    }

    @Transactional
    public TransactionDto updateStatus(UUID id, String status) {
        PaTransactionEntity entity = findEntity(id);
        if ("COMPLETED".equals(entity.getStatus()) || "CANCELLED".equals(entity.getStatus()))
            throw new BadRequestException("Transaction already finalized");
        entity.setStatus(status);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(transactionRepository.save(entity));
    }

    public PaTransactionEntity findEntity(UUID id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Transaction not found"));
    }

    private TransactionDto toDto(PaTransactionEntity e) {
        return TransactionDto.builder()
                .id(e.getId())
                .orderId(e.getOrderId())
                .paymentMethodId(e.getPaymentMethodId())
                .transactionNumber(e.getTransactionNumber())
                .type(e.getType())
                .amount(e.getAmount())
                .status(e.getStatus())
                .notes(e.getNotes())
                .createdAt(e.getCreatedAt())
                .createdBy(e.getCreatedBy())
                .build();
    }
}
