package com.codexly.module.sales.service;

import com.codexly.common.dto.PageDto;
import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.accounting.entity.AcTaxRuleEntity;
import com.codexly.module.accounting.repository.AcTaxRuleRepository;
import com.codexly.module.sales.dto.OrderDto;
import com.codexly.module.sales.dto.OrderItemDto;
import com.codexly.module.sales.dto.QuoteDto;
import com.codexly.module.sales.dto.QuoteItemDto;
import com.codexly.module.sales.entity.SaQuoteEntity;
import com.codexly.module.sales.entity.SaQuoteItemEntity;
import com.codexly.module.sales.repository.SaQuoteItemRepository;
import com.codexly.module.sales.repository.SaQuoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuoteService {

    private final SaQuoteRepository     quoteRepository;
    private final SaQuoteItemRepository quoteItemRepository;
    private final OrderService          orderService;
    private final AcTaxRuleRepository   taxRuleRepository;
    private final SecurityUtil          securityUtil;

    @Transactional(readOnly = true)
    public PageDto<QuoteDto> findByCustomer(UUID customerId, int page, int size) {
        return toPage(quoteRepository.findByCustomerIdOrderByCreatedAtDesc(customerId, PageRequest.of(page, size)));
    }

    @Transactional(readOnly = true)
    public PageDto<QuoteDto> findByStatus(String status, int page, int size) {
        return toPage(quoteRepository.findByStatusOrderByCreatedAtDesc(status, PageRequest.of(page, size)));
    }

    @Transactional(readOnly = true)
    public PageDto<QuoteDto> findBySeller(UUID sellerId, int page, int size) {
        return toPage(quoteRepository.findBySellerIdOrderByCreatedAtDesc(sellerId, PageRequest.of(page, size)));
    }

    @Transactional(readOnly = true)
    public QuoteDto findById(UUID id) {
        return toDto(findEntity(id), quoteItemRepository.findByQuoteId(id));
    }

    @Transactional
    public QuoteDto create(QuoteDto dto) {
        UUID actor = securityUtil.getCurrentUserId();

        BigDecimal subtotal = dto.getItems().stream()
                .map(i -> i.getSalePrice()
                        .multiply(i.getQuantity())
                        .multiply(BigDecimal.ONE.subtract(
                                (i.getDiscountPercentage() != null ? i.getDiscountPercentage() : BigDecimal.ZERO)
                                        .divide(BigDecimal.valueOf(100)))))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal combinedRate = taxRuleRepository.findByTypeAndIsActiveTrue("SALE").stream()
                .map(AcTaxRuleEntity::getRate)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tax   = subtotal.multiply(combinedRate.divide(BigDecimal.valueOf(100)));
        BigDecimal total = subtotal.add(tax);

        SaQuoteEntity entity = SaQuoteEntity.builder()
                .customerId(dto.getCustomerId())
                .sellerId(dto.getSellerId() != null ? dto.getSellerId() : actor)
                .couponId(dto.getCouponId())
                .source(dto.getSource() != null ? dto.getSource() : "MANUAL")
                .status("DRAFT")
                .withdrawalType(dto.getWithdrawalType() != null ? dto.getWithdrawalType() : "DELIVERY")
                .subtotal(subtotal)
                .discount(BigDecimal.ZERO)
                .tax(tax)
                .total(total)
                .notes(dto.getNotes())
                .validUntil(dto.getValidUntil() != null ? dto.getValidUntil() : OffsetDateTime.now().plusDays(30))
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        SaQuoteEntity saved = quoteRepository.save(entity);

        List<SaQuoteItemEntity> items = dto.getItems().stream().map(i ->
                quoteItemRepository.save(SaQuoteItemEntity.builder()
                        .quoteId(saved.getId())
                        .variantId(i.getVariantId())
                        .warehouseId(i.getWarehouseId())
                        .quantity(i.getQuantity())
                        .salePrice(i.getSalePrice())
                        .discountPercentage(i.getDiscountPercentage() != null ? i.getDiscountPercentage() : BigDecimal.ZERO)
                        .notes(i.getNotes())
                        .build())
        ).toList();

        return toDto(saved, items);
    }

    @Transactional
    public QuoteDto updateStatus(UUID id, String status) {
        SaQuoteEntity entity = findEntity(id);
        if ("CONVERTED".equals(entity.getStatus()) || "EXPIRED".equals(entity.getStatus()))
            throw new BadRequestException("Quote already finalized");
        entity.setStatus(status);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        quoteRepository.save(entity);
        return toDto(entity, quoteItemRepository.findByQuoteId(id));
    }

    @Transactional
    public OrderDto convert(UUID id) {
        SaQuoteEntity quote = findEntity(id);
        if (!"APPROVED".equals(quote.getStatus()))
            throw new BadRequestException("Only APPROVED quotes can be converted to orders");
        if (quote.getOrderId() != null)
            throw new BadRequestException("Quote already converted to order " + quote.getOrderId());
        if (quote.getValidUntil() != null && OffsetDateTime.now().isAfter(quote.getValidUntil()))
            throw new BadRequestException("Quote has expired");

        List<SaQuoteItemEntity> items = quoteItemRepository.findByQuoteId(id);

        OrderDto orderDto = OrderDto.builder()
                .customerId(quote.getCustomerId())
                .sellerId(quote.getSellerId())
                .couponId(quote.getCouponId())
                .source(quote.getSource())
                .withdrawalType(quote.getWithdrawalType())
                .notes(quote.getNotes())
                .items(items.stream().map(i -> OrderItemDto.builder()
                        .variantId(i.getVariantId())
                        .warehouseId(i.getWarehouseId())
                        .quantity(i.getQuantity())
                        .salePrice(i.getSalePrice())
                        .discountPercentage(i.getDiscountPercentage())
                        .build()).toList())
                .build();

        OrderDto order = orderService.create(orderDto);

        quote.setOrderId(order.getId());
        quote.setStatus("CONVERTED");
        quote.setUpdatedBy(securityUtil.getCurrentUserId());
        quoteRepository.save(quote);

        return order;
    }

    public SaQuoteEntity findEntity(UUID id) {
        return quoteRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Quote not found"));
    }

    private PageDto<QuoteDto> toPage(Page<SaQuoteEntity> page) {
        return PageDto.<QuoteDto>builder()
                .content(page.getContent().stream()
                        .map(e -> toDto(e, quoteItemRepository.findByQuoteId(e.getId()))).toList())
                .page(page.getNumber()).size(page.getSize())
                .totalElements(page.getTotalElements()).totalPages(page.getTotalPages()).last(page.isLast())
                .build();
    }

    private QuoteDto toDto(SaQuoteEntity e, List<SaQuoteItemEntity> items) {
        return QuoteDto.builder()
                .id(e.getId())
                .customerId(e.getCustomerId())
                .sellerId(e.getSellerId())
                .couponId(e.getCouponId())
                .source(e.getSource())
                .status(e.getStatus())
                .withdrawalType(e.getWithdrawalType())
                .subtotal(e.getSubtotal())
                .discount(e.getDiscount())
                .tax(e.getTax())
                .total(e.getTotal())
                .notes(e.getNotes())
                .validUntil(e.getValidUntil())
                .orderId(e.getOrderId())
                .createdAt(e.getCreatedAt())
                .items(items.stream().map(i -> QuoteItemDto.builder()
                        .id(i.getId())
                        .quoteId(i.getQuoteId())
                        .variantId(i.getVariantId())
                        .warehouseId(i.getWarehouseId())
                        .quantity(i.getQuantity())
                        .salePrice(i.getSalePrice())
                        .discountPercentage(i.getDiscountPercentage())
                        .notes(i.getNotes())
                        .build()).toList())
                .build();
    }
}
