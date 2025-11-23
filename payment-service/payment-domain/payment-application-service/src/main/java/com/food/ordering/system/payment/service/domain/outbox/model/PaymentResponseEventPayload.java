package com.food.ordering.system.payment.service.domain.outbox.model;

import com.food.ordering.system.valueobject.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class PaymentResponseEventPayload {
    private UUID paymentId;
    private UUID orderId;
    private PaymentStatus paymentStatus;
    private List<String> failureMessages;
}
