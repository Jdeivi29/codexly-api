package com.codexly.module.treasury.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.accounting.dto.JournalDto;
import com.codexly.module.accounting.dto.JournalItemDto;
import com.codexly.module.accounting.service.JournalService;
import com.codexly.module.system.service.SettingService;
import com.codexly.module.treasury.dto.CashClosingDto;
import com.codexly.module.treasury.dto.CashMovementDto;
import com.codexly.module.treasury.dto.CashRegisterDto;
import com.codexly.module.treasury.entity.TeCashClosingEntity;
import com.codexly.module.treasury.entity.TeCashMovementEntity;
import com.codexly.module.treasury.entity.TeCashRegisterEntity;
import com.codexly.module.treasury.repository.TeCashClosingRepository;
import com.codexly.module.treasury.repository.TeCashMovementRepository;
import com.codexly.module.treasury.repository.TeCashRegisterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CashRegisterService {

    private final TeCashRegisterRepository cashRegisterRepository;
    private final TeCashMovementRepository movementRepository;
    private final TeCashClosingRepository  closingRepository;
    private final JournalService           journalService;
    private final SettingService           settingService;
    private final SecurityUtil             securityUtil;

    @Transactional(readOnly = true)
    public List<CashRegisterDto> findAllActive() {
        return cashRegisterRepository.findByIsActiveTrue().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CashRegisterDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional(readOnly = true)
    public List<CashMovementDto> findMovements(UUID cashRegisterId) {
        return movementRepository.findByCashRegisterIdOrderByCreatedAtDesc(cashRegisterId)
                .stream().map(this::toMovementDto).toList();
    }

    @Transactional(readOnly = true)
    public List<CashClosingDto> findClosings(UUID cashRegisterId) {
        return closingRepository.findByCashRegisterIdOrderByClosedAtDesc(cashRegisterId)
                .stream().map(this::toClosingDto).toList();
    }

    @Transactional
    public CashRegisterDto create(CashRegisterDto dto) {
        if (cashRegisterRepository.existsByName(dto.getName()))
            throw new ConflictException("Cash register name already exists");

        TeCashRegisterEntity entity = TeCashRegisterEntity.builder()
                .name(dto.getName())
                .warehouseId(dto.getWarehouseId())
                .balance(BigDecimal.ZERO)
                .isActive(true)
                .build();
        return toDto(cashRegisterRepository.save(entity));
    }

    @Transactional
    public CashMovementDto registerMovement(CashMovementDto dto) {
        TeCashRegisterEntity register = findEntity(dto.getCashRegisterId());

        if ("OUT".equals(dto.getType()) && register.getBalance().compareTo(dto.getAmount()) < 0)
            throw new BadRequestException("Insufficient cash register balance");

        TeCashMovementEntity movement = TeCashMovementEntity.builder()
                .cashRegisterId(dto.getCashRegisterId())
                .type(dto.getType())
                .amount(dto.getAmount())
                .description(dto.getDescription())
                .referenceId(dto.getReferenceId())
                .referenceType(dto.getReferenceType())
                .build();
        movementRepository.save(movement);

        if ("IN".equals(dto.getType())) {
            register.setBalance(register.getBalance().add(dto.getAmount()));
        } else {
            register.setBalance(register.getBalance().subtract(dto.getAmount()));
        }
        register.setUpdatedBy(securityUtil.getCurrentUserId());
        cashRegisterRepository.save(register);

        return toMovementDto(movement);
    }

    @Transactional
    public CashClosingDto close(UUID cashRegisterId, String notes) {
        TeCashRegisterEntity register = findEntity(cashRegisterId);

        List<TeCashMovementEntity> movements = movementRepository.findByCashRegisterIdOrderByCreatedAtDesc(cashRegisterId);
        BigDecimal totalIn  = movements.stream().filter(m -> "IN".equals(m.getType())).map(TeCashMovementEntity::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalOut = movements.stream().filter(m -> "OUT".equals(m.getType())).map(TeCashMovementEntity::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        TeCashClosingEntity closing = TeCashClosingEntity.builder()
                .cashRegisterId(cashRegisterId)
                .openingBalance(register.getBalance().subtract(totalIn).add(totalOut))
                .closingBalance(register.getBalance())
                .totalIn(totalIn)
                .totalOut(totalOut)
                .notes(notes)
                .closedAt(OffsetDateTime.now())
                .build();

        TeCashClosingEntity saved = closingRepository.save(closing);

        BigDecimal net = totalIn.subtract(totalOut);
        if (net.compareTo(BigDecimal.ZERO) != 0) {
            try {
                String cashAccountId     = settingService.findByKey("CASH_ACCOUNT_ID").getValue();
                String clearingAccountId = settingService.findByKey("CASH_CLEARING_ACCOUNT_ID").getValue();
                journalService.create(JournalDto.builder()
                        .referenceId(saved.getId())
                        .referenceType("CASH_CLOSING")
                        .type("CASH_CLOSING")
                        .description("Cash closing " + register.getName())
                        .items(List.of(
                                JournalItemDto.builder()
                                        .accountId(UUID.fromString(cashAccountId))
                                        .debitAmount(net.compareTo(BigDecimal.ZERO) > 0 ? net : BigDecimal.ZERO)
                                        .creditAmount(net.compareTo(BigDecimal.ZERO) < 0 ? net.negate() : BigDecimal.ZERO)
                                        .description("Cash in/out net")
                                        .build(),
                                JournalItemDto.builder()
                                        .accountId(UUID.fromString(clearingAccountId))
                                        .debitAmount(net.compareTo(BigDecimal.ZERO) < 0 ? net.negate() : BigDecimal.ZERO)
                                        .creditAmount(net.compareTo(BigDecimal.ZERO) > 0 ? net : BigDecimal.ZERO)
                                        .description("Cash clearing")
                                        .build()))
                        .build());
            } catch (Exception e) {
                log.warn("Cash closing journal skipped for register {}: {}", cashRegisterId, e.getMessage());
            }
        }

        return toClosingDto(saved);
    }

    @Transactional
    public void deactivate(UUID id) {
        TeCashRegisterEntity entity = findEntity(id);
        entity.setIsActive(false);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        cashRegisterRepository.save(entity);
    }

    public TeCashRegisterEntity findEntity(UUID id) {
        return cashRegisterRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cash register not found"));
    }

    private CashRegisterDto toDto(TeCashRegisterEntity e) {
        return CashRegisterDto.builder()
                .id(e.getId())
                .name(e.getName())
                .warehouseId(e.getWarehouseId())
                .balance(e.getBalance())
                .isActive(e.getIsActive())
                .build();
    }

    private CashMovementDto toMovementDto(TeCashMovementEntity e) {
        return CashMovementDto.builder()
                .id(e.getId())
                .cashRegisterId(e.getCashRegisterId())
                .type(e.getType())
                .amount(e.getAmount())
                .description(e.getDescription())
                .referenceId(e.getReferenceId())
                .referenceType(e.getReferenceType())
                .createdAt(e.getCreatedAt())
                .createdBy(e.getCreatedBy())
                .build();
    }

    private CashClosingDto toClosingDto(TeCashClosingEntity e) {
        return CashClosingDto.builder()
                .id(e.getId())
                .cashRegisterId(e.getCashRegisterId())
                .openingBalance(e.getOpeningBalance())
                .closingBalance(e.getClosingBalance())
                .totalIn(e.getTotalIn())
                .totalOut(e.getTotalOut())
                .notes(e.getNotes())
                .closedAt(e.getClosedAt())
                .createdBy(e.getCreatedBy())
                .build();
    }
}
