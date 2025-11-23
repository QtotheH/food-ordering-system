package com.food.ordering.system.order.service.domain.event;

import com.food.ordering.system.order.service.domain.entity.Order;
import lombok.Getter;

@Getter
public class OrderCreatedEvent extends OrderEvent{
    public OrderCreatedEvent(Order order){
        super(order);
    }
}
