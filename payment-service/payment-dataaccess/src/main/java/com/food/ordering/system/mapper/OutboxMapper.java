package com.food.ordering.system.mapper;

import com.food.ordering.system.entity.outbox.OrderOutboxEntity;
import com.food.ordering.system.outbox.model.PaymentResponseEventMessage;
import org.springframework.stereotype.Component;

@Component
public class OutboxMapper {
    public OrderOutboxEntity paymentResponseEventMessageToOrderOutboxEntity(PaymentResponseEventMessage message){
        return OrderOutboxEntity.builder()
                .eventId(message.getEventId())
                .payload(message.getPayload())
                .createdAt(message.getCreatedAt())
                .processed(false)
                .build();
    }

    public PaymentResponseEventMessage orderOutboxEntityToPaymentResponseEventMessage(OrderOutboxEntity entity){
        return PaymentResponseEventMessage.builder()
                .eventId(entity.getEventId())
                .payload(entity.getPayload())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
