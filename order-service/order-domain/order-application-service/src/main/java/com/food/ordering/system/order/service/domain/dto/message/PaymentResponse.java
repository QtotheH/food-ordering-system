package com.food.ordering.system.order.service.domain.dto.message;

import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.PaymentStatus;

import java.util.List;
import java.util.UUID;

public class PaymentResponse {
    private UUID paymentId;
    private UUID orderId;
    private UUID customerId;
    private Money price;
    private PaymentStatus paymentStatus;
    private List<String> failureMessage;
}
