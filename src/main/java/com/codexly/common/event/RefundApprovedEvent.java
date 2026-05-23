package com.codexly.common.event;

import java.math.BigDecimal;
import java.util.UUID;

public record RefundApprovedEvent(UUID refundId, UUID orderId, UUID transactionId, BigDecimal amount) {}
