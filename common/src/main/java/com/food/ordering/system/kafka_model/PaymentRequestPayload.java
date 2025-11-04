package com.food.ordering.system.kafka_model;

import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class PaymentRequestPayload {
    private UUID orderId;
    private UUID customerId;
    private Money price;
    private OrderStatus orderStatus;
}
