package com.food.ordering.system.order.service.domain.event;

import com.food.ordering.system.order.service.domain.entity.Order;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.ZonedDateTime;

@Getter
@Builder
public class OrderCreatedEvent {
    private final Order order;
    private final ZonedDateTime createdAt;
}
