package com.food.ordering.system.order.service.dataaccess.mapper;

import com.food.ordering.system.order.service.dataaccess.entity.outbox.PaymentOutboxEntity;
import com.food.ordering.system.order.service.dataaccess.entity.outbox.RestaurantOutboxEntity;
import com.food.ordering.system.order.service.domain.outbox.model.PaymentEventMessage;
import com.food.ordering.system.order.service.domain.outbox.model.RestaurantEventMessage;
import org.springframework.stereotype.Component;

@Component
public class OutboxMapper {
    public PaymentOutboxEntity paymentEventMessageToPaymentOutboxEntity(PaymentEventMessage message){
        return PaymentOutboxEntity.builder()
                .eventId(message.getEventId())
                .payload(message.getPayload())
                .createdAt(message.getCreatedAt())
                .processed(false)
                .build();
    }

    public PaymentEventMessage paymentOutboxEntityToPaymentEventMessage(PaymentOutboxEntity entity){
        return PaymentEventMessage.builder()
                .eventId(entity.getEventId())
                .payload(entity.getPayload())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public RestaurantOutboxEntity restaurantEventMessageToRestaurantOutboxEntity(RestaurantEventMessage message){
        return RestaurantOutboxEntity.builder()
                .eventId(message.getEventId())
                .payload(message.getPayload())
                .createdAt(message.getCreatedAt())
                .processed(false)
                .build();
    }

    public RestaurantEventMessage restaurantOutboxEntityToRestaurantEventMessage(RestaurantOutboxEntity entity){
        return RestaurantEventMessage.builder()
                .eventId(entity.getEventId())
                .payload(entity.getPayload())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
