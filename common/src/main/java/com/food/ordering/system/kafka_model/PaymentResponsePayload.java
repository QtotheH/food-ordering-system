package com.food.ordering.system.kafka_model;

import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class PaymentResponsePayload {
    private UUID paymentId;
    private UUID orderId;
    private PaymentStatus paymentStatus;
    private List<String> failureMessage;
}
