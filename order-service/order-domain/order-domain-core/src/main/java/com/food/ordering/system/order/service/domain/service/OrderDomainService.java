package com.food.ordering.system.order.service.domain.service;

import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.event.OrderCancellingEvent;
import com.food.ordering.system.order.service.domain.event.OrderCreatedEvent;
import com.food.ordering.system.order.service.domain.event.OrderPaidEvent;
import com.food.ordering.system.order.service.domain.valueobject.OrderRating;

import java.util.List;

public interface OrderDomainService {
    void validateAndInitiateOrderRating(Order order, OrderRating rating);
    OrderCreatedEvent validateAndInitiateOrder(Order order);
    OrderPaidEvent payOrder(Order order);
    OrderCancellingEvent initCancelOrder(Order order, List<String> failureMessages);
    void cancelOrder(Order order, List<String> failureMessages);
    void completedOrder(Order order);
}
