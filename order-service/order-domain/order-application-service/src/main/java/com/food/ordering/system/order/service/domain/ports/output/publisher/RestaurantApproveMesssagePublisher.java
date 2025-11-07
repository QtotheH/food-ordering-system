package com.food.ordering.system.order.service.domain.ports.output.publisher;

import com.food.ordering.system.order.service.domain.event.OrderPaidEvent;

public interface RestaurantApproveMesssagePublisher {
    public void publish(OrderPaidEvent event);
}
