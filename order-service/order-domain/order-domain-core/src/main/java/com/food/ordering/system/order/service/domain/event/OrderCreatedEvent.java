package com.food.ordering.system.order.service.domain.event;

import com.food.ordering.system.order.service.domain.entity.Order;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.ZonedDateTime;

@Getter
@Builder
public class OrderCreatedEvent extends OrderEvent{
    public OrderCreatedEvent(Order order, ZonedDateTime createdAt){
        super(order, createdAt);
    }
}
