package com.food.ordering.system.payment.service.domain.dto;

import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
public class PaymentRequest {
    private UUID orderId;
    private UUID customerId;
    private BigDecimal price;
}
