package com.food.ordering.system.order.service.domain.outbox.model;

import com.food.ordering.system.valueobject.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
public class PaymentEventPayload {
    private UUID orderId;
    private UUID customerId;
    private BigDecimal price;
    private OrderStatus orderStatus;
}
