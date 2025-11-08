package com.food.ordering.system.order.service.domain.ports.output.publisher;

import com.food.ordering.system.order.service.domain.event.OrderPaidEvent;

public interface RestaurantApproveMessagePublisher {
    public void publish(OrderPaidEvent event);
}
