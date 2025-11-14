package com.food.ordering.system.restaurant.service.dataaccess.mapper;

import com.food.ordering.system.restaurant.service.dataaccess.entity.outbox.OrderOutboxEntity;
import com.food.ordering.system.restaurant.service.domain.outbox.model.RestaurantResponseEventMessage;
import org.springframework.stereotype.Component;

@Component
public class OutboxMapper {
    public OrderOutboxEntity restaurantResponseEventMessageToOrderOutboxEntity(RestaurantResponseEventMessage message){
        return OrderOutboxEntity.builder()
                .eventId(message.getEventId())
                .payload(message.getPayload())
                .createdAt(message.getCreatedAt())
                .processed(false)
                .build();
    }

    public RestaurantResponseEventMessage orderOutboxEntityToRestaurantResponseEventMessage(OrderOutboxEntity entity){
        return RestaurantResponseEventMessage.builder()
                .eventId(entity.getEventId())
                .payload(entity.getPayload())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
