package com.codexly.common.event;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentCompletedEvent(UUID orderId, UUID customerId, UUID transactionId, BigDecimal amount) {}
