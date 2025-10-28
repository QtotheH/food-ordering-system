package com.food.ordering.system.dto;

import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class PaymentRequest {
    private UUID sagaId; // ID saga transaction — quản lý giao dịch phân tán giữa các microservices (Order ↔ Payment ↔ Restaurant).
    private UUID orderId;
    private UUID customerId;
    private Money price;
    private OrderStatus orderStatus;
}
