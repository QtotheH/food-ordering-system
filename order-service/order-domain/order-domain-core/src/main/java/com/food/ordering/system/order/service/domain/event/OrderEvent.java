package com.food.ordering.system.order.service.domain.event;

import com.food.ordering.system.order.service.domain.entity.Order;
import lombok.Getter;

import java.time.ZonedDateTime;
import java.util.UUID;

@Getter
public abstract class OrderEvent {
    private final UUID eventId;
    private final Order order;
    private final ZonedDateTime createdAt;

    protected OrderEvent(Order order) {
        eventId = UUID.randomUUID();
        this.order = order;
        createdAt = ZonedDateTime.now();
    }
}
