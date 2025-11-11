package com.food.ordering.system.kafka.message;

import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequestPayload {
    private UUID orderId;
    private UUID customerId;
    private BigDecimal price;
    private OrderStatus orderStatus;
}
