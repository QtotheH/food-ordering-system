package com.food.ordering.system.order.service.messaging.mapper;

import com.food.ordering.system.kafka_event.PaymentRequestMessage;
import com.food.ordering.system.kafka_event.PaymentRequestPayload;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.event.OrderCreatedEvent;
import org.springframework.stereotype.Component;

@Component
public class OrderMessagingMapper {
    public PaymentRequestMessage orderCreatedEventToPaymentRequestMessage(OrderCreatedEvent event){
        Order order = event.getOrder();
        PaymentRequestPayload payload = PaymentRequestPayload.builder()
                .orderId(order.getOrderId())
                .customerId(order.getCustomerId())
                .price(order.getPrice())
                .orderStatus(order.getOrderStatus())
                .build();
        return new PaymentRequestMessage(payload);
    }
}
