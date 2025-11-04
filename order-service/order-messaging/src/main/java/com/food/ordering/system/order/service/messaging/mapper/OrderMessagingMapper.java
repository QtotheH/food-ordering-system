package com.food.ordering.system.order.service.messaging.mapper;

import com.food.ordering.system.kafka_model.Item;
import com.food.ordering.system.kafka_model.PaymentRequestMessage;
import com.food.ordering.system.kafka_model.PaymentRequestPayload;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.entity.OrderItem;
import com.food.ordering.system.order.service.domain.event.OrderCreatedEvent;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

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
