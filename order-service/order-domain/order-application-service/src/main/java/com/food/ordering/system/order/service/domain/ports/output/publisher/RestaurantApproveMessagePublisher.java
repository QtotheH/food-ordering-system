package com.food.ordering.system.order.service.domain.ports.output.publisher;

import com.food.ordering.system.order.service.domain.event.OrderPaidEvent;
import com.food.ordering.system.order.service.domain.outbox.model.RestaurantEventMessage;

public interface RestaurantApproveMessagePublisher {
    void publish(RestaurantEventMessage message);
}
