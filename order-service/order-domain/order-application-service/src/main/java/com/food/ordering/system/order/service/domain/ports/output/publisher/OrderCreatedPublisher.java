package com.food.ordering.system.order.service.domain.ports.output.publisher;

import com.food.ordering.system.order.service.domain.event.OrderCreatedEvent;

public interface OrderCreatedPublisher {
    public void publish(OrderCreatedEvent orderCreatedEvent);
}
