package com.food.ordering.system.order.service.domain.dto.message;

import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class PaymentResponse {
    private UUID paymentId;
    private UUID orderId;
    private UUID customerId;
    private Money price;
    private List<String> failureMessage;
}
