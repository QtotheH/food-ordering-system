package com.food.ordering.system.order.service.domain.event;

import com.food.ordering.system.order.service.domain.entity.Order;
import lombok.Getter;

@Getter
public class OrderPaidEvent extends OrderEvent{
    public OrderPaidEvent(Order order){
        super(order);
    }
}
