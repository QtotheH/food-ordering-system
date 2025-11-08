package com.food.ordering.system.kafka.message;

import com.food.ordering.system.valueobject.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class PaymentResponsePayload {
    private final UUID paymentId;
    private final UUID orderId;
    private final PaymentStatus paymentStatus;
    private final List<String> failureMessages;
}
