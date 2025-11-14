package com.food.ordering.system.order.service.domain.ports.output.repository;


import com.food.ordering.system.order.service.domain.outbox.model.RestaurantEventMessage;

import java.util.List;

public interface RestaurantOutboxRepository {
    void save(RestaurantEventMessage message);
    List<RestaurantEventMessage> findUnprocessedMessages();
    void processEventMessage(RestaurantEventMessage message);
}
