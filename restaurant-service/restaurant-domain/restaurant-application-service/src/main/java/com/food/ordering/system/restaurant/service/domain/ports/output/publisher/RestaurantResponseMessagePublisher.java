package com.food.ordering.system.restaurant.service.domain.ports.output.publisher;

import com.food.ordering.system.restaurant.service.domain.event.OrderApprovalEvent;

public interface RestaurantResponseMessagePublisher {
    void publish(OrderApprovalEvent event);
}
