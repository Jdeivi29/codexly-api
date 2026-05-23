package com.codexly.common.event;

import java.util.UUID;

public record OrderStatusChangedEvent(UUID orderId, UUID customerId, String fromStatus, String toStatus) {}
