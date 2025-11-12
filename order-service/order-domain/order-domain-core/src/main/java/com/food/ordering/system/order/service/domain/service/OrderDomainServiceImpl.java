package com.food.ordering.system.order.service.domain.service;

import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.event.OrderCancellingEvent;
import com.food.ordering.system.order.service.domain.event.OrderCreatedEvent;
import com.food.ordering.system.order.service.domain.event.OrderPaidEvent;
import com.food.ordering.system.order.service.domain.valueobject.OrderRating;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.List;

@Slf4j
@Service
public class OrderDomainServiceImpl implements OrderDomainService{
    @Override
    public void validateAndInitiateOrderRating(Order order, OrderRating rating){
        order.validateAndInitializeRating(rating);
    }

    @Override
    public OrderCreatedEvent validateAndInitiateOrder(Order order){
        order.validateAndInitiateOrder();
        return new OrderCreatedEvent(order, ZonedDateTime.now());
    }

    @Override
    public OrderPaidEvent payOrder(Order order){
        order.pay();
        return new OrderPaidEvent(order, ZonedDateTime.now());
    }

    @Override
    public void cancelOrder(Order order, List<String> failureMessages){
        order.cancelOrder(failureMessages);
    }

    @Override
    public void completedOrder(Order order) {
        order.completedOrder();
    }

    @Override
    public OrderCancellingEvent initCancelOrder(Order order, List<String> failureMessages) {
        order.initCancel(failureMessages);
        return new OrderCancellingEvent(order, ZonedDateTime.now());
    }
}
