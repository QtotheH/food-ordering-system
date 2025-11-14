package com.food.ordering.system.kafka.message;

import com.food.ordering.system.valueobject.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequestMessage
{
    private UUID eventId;
    private ZonedDateTime createdAt;
    private UUID orderId;
    private UUID customerId;
    private BigDecimal price;
    private OrderStatus orderStatus;
}
