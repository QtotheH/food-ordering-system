package com.food.ordering.system.kafka.message;

import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class PaymentRequestPayload {
    private final UUID orderId;
    private final UUID customerId;
    private final Money price;
    private final OrderStatus orderStatus;
}
