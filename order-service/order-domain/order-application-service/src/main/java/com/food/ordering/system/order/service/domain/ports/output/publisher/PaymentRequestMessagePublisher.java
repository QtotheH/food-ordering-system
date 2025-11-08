package com.food.ordering.system.order.service.domain.ports.output.publisher;

import com.food.ordering.system.order.service.domain.event.OrderEvent;

public interface PaymentRequestMessagePublisher {
    public void publish(OrderEvent orderEvent);
}
