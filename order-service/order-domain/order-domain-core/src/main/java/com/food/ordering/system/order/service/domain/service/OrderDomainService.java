package com.food.ordering.system.order.service.domain.service;

import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.event.OrderCreatedEvent;

public interface OrderDomainService {
    OrderCreatedEvent validateAndInitiateOrder(Order order);
}
