package com.food.ordering.system.restaurant.service.domain.ports.output.publisher;

import com.food.ordering.system.restaurant.service.domain.event.OrderApprovalEvent;
import com.food.ordering.system.restaurant.service.domain.outbox.model.RestaurantResponseEventMessage;

public interface RestaurantResponseMessagePublisher {
    void publish(RestaurantResponseEventMessage message);
}
