package com.codexly.module.sales.service;

import com.codexly.common.event.OrderStatusChangedEvent;
import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.accounting.entity.AcTaxRuleEntity;
import com.codexly.module.accounting.repository.AcTaxRuleRepository;
import com.codexly.module.iam.service.AuditService;
import com.codexly.module.inventory.dto.StockAdjustDto;
import com.codexly.module.inventory.service.StockService;
import com.codexly.module.crm.entity.CrCustomerEntity;
import com.codexly.module.crm.repository.CrCustomerRepository;
import com.codexly.module.sales.dto.*;
import com.codexly.module.sales.entity.*;
import com.codexly.module.sales.record.OrderSummaryRow;
import com.codexly.module.sales.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.codexly.common.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Map<String, Set<String>> VALID_TRANSITIONS = Map.of(
        "CREATED",        Set.of("CONFIRMED", "CANCELLED"),
        "CONFIRMED",      Set.of("IN_PREPARATION", "CANCELLED"),
        "IN_PREPARATION", Set.of("SHIPPED", "CANCELLED"),
        "SHIPPED",        Set.of("COMPLETED", "RETURNED"),
        "RETURNED",       Set.of(),
        "COMPLETED",      Set.of(),
        "CANCELLED",      Set.of()
    );

    private final SaOrderRepository            orderRepository;
    private final SaOrderItemRepository        orderItemRepository;
    private final SaOrderMovementRepository    movementRepository;
    private final SaCouponRepository           couponRepository;
    private final SaCouponRedemptionRepository redemptionRepository;
    private final StockService                 stockService;
    private final AcTaxRuleRepository          taxRuleRepository;
    private final CrCustomerRepository         customerRepository;
    private final AuditService                 auditService;
    private final SecurityUtil                 securityUtil;
    private final ApplicationEventPublisher    eventPublisher;

    @Transactional(readOnly = true)
    public PageDto<OrderSummaryDto> findAllActive(int page, int size) {
        return toPage(orderRepository.findAllActive(PageRequest.of(page, size)));
    }

    @Transactional(readOnly = true)
    public PageDto<OrderSummaryDto> findByCustomer(UUID customerId, int page, int size) {
        return toPage(orderRepository.findByCustomerId(customerId, PageRequest.of(page, size)));
    }

    @Transactional(readOnly = true)
    public PageDto<OrderSummaryDto> findByStatus(String status, int page, int size) {
        return toPage(orderRepository.findByStatus(status, PageRequest.of(page, size)));
    }

    @Transactional(readOnly = true)
    public OrderDto findById(UUID id) {
        SaOrderEntity order = findEntity(id);
        List<SaOrderItemEntity> items = orderItemRepository.findByOrderId(id);
        List<SaOrderMovementEntity> movements = movementRepository.findByOrderIdOrderByCreatedAtAsc(id);
        return toDto(order, items, movements);
    }

    @Transactional
    public OrderDto create(OrderDto dto) {
        UUID actor = securityUtil.getCurrentUserId();

        BigDecimal subtotal = dto.getItems().stream()
                .map(i -> i.getSalePrice()
                        .multiply(i.getQuantity())
                        .multiply(BigDecimal.ONE.subtract(
                                (i.getDiscountPercentage() != null ? i.getDiscountPercentage() : BigDecimal.ZERO)
                                        .divide(BigDecimal.valueOf(100)))))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal discount = BigDecimal.ZERO;
        UUID couponId = dto.getCouponId();

        if (couponId != null) {
            SaCouponEntity coupon = couponRepository.findById(couponId)
                    .orElseThrow(() -> new NotFoundException("Coupon not found"));
            validateCoupon(coupon, dto.getCustomerId(), subtotal);
            discount = applyCouponDiscount(coupon, subtotal);
            coupon.setUsedCount(coupon.getUsedCount() + 1);
            couponRepository.save(coupon);
        }

        BigDecimal taxableAmount = subtotal.subtract(discount);
        BigDecimal combinedRate = taxRuleRepository.findByTypeAndIsActiveTrue("SALE").stream()
                .map(AcTaxRuleEntity::getRate)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tax = taxableAmount.multiply(combinedRate.divide(BigDecimal.valueOf(100)));
        BigDecimal total = taxableAmount.add(tax);

        if (dto.getCustomerId() != null) {
            customerRepository.findById(dto.getCustomerId()).ifPresent(customer -> {
                if (customer.getCreditLimit() > 0) {
                    long available = customer.getCreditLimit() - customer.getCreditUsed();
                    if (total.longValue() > available)
                        throw new BadRequestException("Order total " + total +
                                " exceeds available credit " + available);
                    customer.setCreditUsed(customer.getCreditUsed() + total.longValue());
                    customerRepository.save(customer);
                }
            });
        }

        boolean isManual = dto.getSellerId() != null;
        String initialStatus = isManual ? "CONFIRMED" : "CREATED";

        SaOrderEntity order = SaOrderEntity.builder()
                .customerId(dto.getCustomerId())
                .sellerId(dto.getSellerId())
                .couponId(couponId)
                .source(dto.getSource() != null ? dto.getSource() : (isManual ? "MANUAL" : "APP"))
                .status(initialStatus)
                .paymentStatus("PENDING")
                .shipmentStatus("PENDING")
                .withdrawalType(dto.getWithdrawalType() != null ? dto.getWithdrawalType() : "DELIVERY")
                .subtotal(subtotal)
                .discount(discount)
                .tax(tax)
                .total(total)
                .notes(dto.getNotes())
                .build();
        order.setCreatedBy(actor);
        order.setUpdatedBy(actor);
        SaOrderEntity saved = orderRepository.save(order);

        List<SaOrderItemEntity> items = dto.getItems().stream().map(i -> {
            long requested  = i.getQuantity().longValue();
            long reservable = 0L;
            long backordered = 0L;
            if (i.getWarehouseId() != null) {
                long available = stockService.getAvailable(i.getVariantId(), i.getWarehouseId());
                reservable  = Math.min(requested, available);
                backordered = requested - reservable;
            }
            SaOrderItemEntity item = SaOrderItemEntity.builder()
                    .orderId(saved.getId())
                    .variantId(i.getVariantId())
                    .warehouseId(i.getWarehouseId())
                    .serialNumber(i.getSerialNumber())
                    .quantity(i.getQuantity())
                    .purchasePrice(i.getPurchasePrice() != null ? i.getPurchasePrice() : BigDecimal.ZERO)
                    .salePrice(i.getSalePrice())
                    .discountPercentage(i.getDiscountPercentage() != null ? i.getDiscountPercentage() : BigDecimal.ZERO)
                    .commission(i.getCommission() != null ? i.getCommission() : BigDecimal.ZERO)
                    .isSerialized(i.getIsSerialized() != null ? i.getIsSerialized() : false)
                    .backorderQuantity(BigDecimal.valueOf(backordered))
                    .build();
            SaOrderItemEntity saved2 = orderItemRepository.save(item);
            if (reservable > 0) {
                stockService.reserveStock(StockAdjustDto.builder()
                        .variantId(i.getVariantId())
                        .warehouseId(i.getWarehouseId())
                        .quantity(reservable)
                        .notes("Order " + saved.getId())
                        .build());
            }
            return saved2;
        }).toList();

        movementRepository.save(SaOrderMovementEntity.builder()
                .orderId(saved.getId())
                .toStatus(initialStatus)
                .type("CREATION")
                .build());

        if (isManual)
            movementRepository.save(SaOrderMovementEntity.builder()
                    .orderId(saved.getId())
                    .fromStatus("CREATED")
                    .toStatus("CONFIRMED")
                    .type("SELLER_ASSIGNED")
                    .notes("Manual order created by seller " + dto.getSellerId())
                    .build());

        if (couponId != null) {
            redemptionRepository.save(SaCouponRedemptionEntity.builder()
                    .couponId(couponId)
                    .orderId(saved.getId())
                    .customerId(dto.getCustomerId())
                    .discount(discount)
                    .build());
        }

        auditService.log(actor, "CREATE", "SaOrder", saved.getId());
        return toDto(saved, items, movementRepository.findByOrderIdOrderByCreatedAtAsc(saved.getId()));
    }

    @Transactional
    public OrderDto attend(UUID id) {
        SaOrderEntity order = findEntity(id);
        if (order.getSellerId() != null)
            throw new BadRequestException("Order already attended by another seller");
        if (!"CREATED".equals(order.getStatus()))
            throw new BadRequestException("Only orders in CREATED status can be attended");

        UUID actor = securityUtil.getCurrentUserId();
        order.setSellerId(actor);
        order.setStatus("CONFIRMED");
        order.setUpdatedBy(actor);
        orderRepository.save(order);

        movementRepository.save(SaOrderMovementEntity.builder()
                .orderId(id)
                .fromStatus("CREATED")
                .toStatus("CONFIRMED")
                .type("SELLER_ASSIGNED")
                .notes("Attended by seller " + actor)
                .build());

        return toDto(order, orderItemRepository.findByOrderId(id),
                movementRepository.findByOrderIdOrderByCreatedAtAsc(id));
    }

    @Transactional
    public OrderDto updateStatus(UUID id, String toStatus, String notes) {
        SaOrderEntity order = findEntity(id);
        String fromStatus = order.getStatus();

        if ("CONFIRMED".equals(toStatus))
            throw new BadRequestException("Use PATCH /orders/{id}/attend to confirm an order");

        Set<String> allowed = VALID_TRANSITIONS.getOrDefault(fromStatus, Set.of());
        if (!allowed.contains(toStatus))
            throw new BadRequestException("Cannot transition order from " + fromStatus + " to " + toStatus);

        order.setStatus(toStatus);
        order.setUpdatedBy(securityUtil.getCurrentUserId());
        orderRepository.save(order);

        movementRepository.save(SaOrderMovementEntity.builder()
                .orderId(id)
                .fromStatus(fromStatus)
                .toStatus(toStatus)
                .type("STATUS_CHANGE")
                .notes(notes)
                .build());

        List<SaOrderItemEntity> items = orderItemRepository.findByOrderId(id);
        if ("CANCELLED".equals(toStatus)) {
            items.stream().filter(i -> i.getWarehouseId() != null).forEach(i ->
                stockService.releaseStock(StockAdjustDto.builder()
                        .variantId(i.getVariantId())
                        .warehouseId(i.getWarehouseId())
                        .quantity(i.getQuantity().longValue())
                        .notes("Order cancelled " + id)
                        .build()));
            if (order.getCustomerId() != null) {
                customerRepository.findById(order.getCustomerId()).ifPresent(customer -> {
                    if (customer.getCreditLimit() > 0) {
                        long released = Math.min(customer.getCreditUsed(), order.getTotal().longValue());
                        customer.setCreditUsed(customer.getCreditUsed() - released);
                        customerRepository.save(customer);
                    }
                });
            }
        } else if ("COMPLETED".equals(toStatus)) {
            items.stream().filter(i -> i.getWarehouseId() != null).forEach(i ->
                stockService.confirmStock(StockAdjustDto.builder()
                        .variantId(i.getVariantId())
                        .warehouseId(i.getWarehouseId())
                        .quantity(i.getQuantity().longValue())
                        .notes("Order completed " + id)
                        .build()));
        }

        eventPublisher.publishEvent(
                new OrderStatusChangedEvent(order.getId(), order.getCustomerId(), fromStatus, toStatus));

        auditService.log(order.getUpdatedBy(), "STATUS_CHANGE", "SaOrder", id,
                fromStatus, toStatus);
        return toDto(order, items, movementRepository.findByOrderIdOrderByCreatedAtAsc(id));
    }

    @Transactional
    public OrderDto updatePaymentStatus(UUID id, String paymentStatus) {
        SaOrderEntity order = findEntity(id);
        order.setPaymentStatus(paymentStatus);
        order.setUpdatedBy(securityUtil.getCurrentUserId());
        orderRepository.save(order);
        return toDto(order, orderItemRepository.findByOrderId(id),
                movementRepository.findByOrderIdOrderByCreatedAtAsc(id));
    }

    @Transactional
    public OrderDto updateShipmentStatus(UUID id, String shipmentStatus) {
        SaOrderEntity order = findEntity(id);
        order.setShipmentStatus(shipmentStatus);
        order.setUpdatedBy(securityUtil.getCurrentUserId());
        orderRepository.save(order);
        return toDto(order, orderItemRepository.findByOrderId(id),
                movementRepository.findByOrderIdOrderByCreatedAtAsc(id));
    }

    public SaOrderEntity findEntity(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));
    }

    private void validateCoupon(SaCouponEntity coupon, UUID customerId, BigDecimal subtotal) {
        if (!Boolean.TRUE.equals(coupon.getIsActive()))
            throw new BadRequestException("Coupon is not active");
        if (coupon.getMaxUses() != null && coupon.getUsedCount() >= coupon.getMaxUses())
            throw new BadRequestException("Coupon usage limit reached");
        if (coupon.getMinOrderAmount() != null &&
                subtotal.compareTo(BigDecimal.valueOf(coupon.getMinOrderAmount())) < 0)
            throw new BadRequestException("Order does not meet minimum amount for this coupon");
        if (redemptionRepository.existsByCouponIdAndCustomerId(coupon.getId(), customerId))
            throw new BadRequestException("Coupon already used by this customer");
    }

    private BigDecimal applyCouponDiscount(SaCouponEntity coupon, BigDecimal subtotal) {
        if ("PERCENTAGE".equals(coupon.getType()))
            return subtotal.multiply(coupon.getValue().divide(BigDecimal.valueOf(100)));
        return coupon.getValue().min(subtotal);
    }

    private PageDto<OrderSummaryDto> toPage(Page<OrderSummaryRow> page) {
        return PageDto.<OrderSummaryDto>builder()
                .content(page.getContent().stream().map(this::toSummaryDto).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    private OrderSummaryDto toSummaryDto(OrderSummaryRow r) {
        return OrderSummaryDto.builder()
                .orderId(r.getOrderId())
                .customerId(r.getCustomerId())
                .customerName(r.getCustomerName())
                .sellerId(r.getSellerId())
                .status(r.getStatus())
                .paymentStatus(r.getPaymentStatus())
                .shipmentStatus(r.getShipmentStatus())
                .source(r.getSource())
                .total(r.getTotal())
                .createdAt(r.getCreatedAt())
                .build();
    }

    private OrderDto toDto(SaOrderEntity e, List<SaOrderItemEntity> items, List<SaOrderMovementEntity> movements) {
        return OrderDto.builder()
                .id(e.getId())
                .customerId(e.getCustomerId())
                .sellerId(e.getSellerId())
                .couponId(e.getCouponId())
                .source(e.getSource())
                .status(e.getStatus())
                .paymentStatus(e.getPaymentStatus())
                .shipmentStatus(e.getShipmentStatus())
                .withdrawalType(e.getWithdrawalType())
                .subtotal(e.getSubtotal())
                .discount(e.getDiscount())
                .tax(e.getTax())
                .total(e.getTotal())
                .notes(e.getNotes())
                .items(items.stream().map(i -> OrderItemDto.builder()
                        .id(i.getId())
                        .orderId(i.getOrderId())
                        .variantId(i.getVariantId())
                        .warehouseId(i.getWarehouseId())
                        .serialNumber(i.getSerialNumber())
                        .quantity(i.getQuantity())
                        .purchasePrice(i.getPurchasePrice())
                        .salePrice(i.getSalePrice())
                        .discountPercentage(i.getDiscountPercentage())
                        .commission(i.getCommission())
                        .isSerialized(i.getIsSerialized())
                        .backorderQuantity(i.getBackorderQuantity())
                        .build()).toList())
                .movements(movements.stream().map(m -> OrderMovementDto.builder()
                        .id(m.getId())
                        .orderId(m.getOrderId())
                        .fromStatus(m.getFromStatus())
                        .toStatus(m.getToStatus())
                        .type(m.getType())
                        .notes(m.getNotes())
                        .createdAt(m.getCreatedAt())
                        .createdBy(m.getCreatedBy())
                        .build()).toList())
                .build();
    }
}
