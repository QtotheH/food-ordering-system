package com.food.ordering.system.restaurant.service.domain.ports.output.repository;

import com.food.ordering.system.restaurant.service.domain.outbox.model.RestaurantResponseEventMessage;

import java.util.List;

public interface OrderOutboxRepository {
    void save(RestaurantResponseEventMessage message);
    List<RestaurantResponseEventMessage> findUnprocessedMessages();
    void processEventMessage(RestaurantResponseEventMessage message);
}
