package com.food.ordering.system.order.service.domain.service;

import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.event.OrderCreatedEvent;

import java.time.ZonedDateTime;

public class OrderDomainServiceImpl {
    OrderCreatedEvent validateAndInitiateOrder(Order order){
        order.initializeAndValidateOrder();
        return OrderCreatedEvent.builder()
                .order(order)
                .createdAt(ZonedDateTime.now())
                .build();
    }
}
