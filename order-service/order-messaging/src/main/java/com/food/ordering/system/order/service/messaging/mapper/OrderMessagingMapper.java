package com.food.ordering.system.order.service.messaging.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.ordering.system.kafka.message.*;
import com.food.ordering.system.order.service.domain.dto.message.PaymentResponse;
import com.food.ordering.system.order.service.domain.dto.message.RestaurantResponse;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.entity.OrderItem;
import com.food.ordering.system.order.service.domain.event.OrderPaidEvent;
import com.food.ordering.system.order.service.domain.outbox.model.PaymentEventMessage;
import com.food.ordering.system.order.service.domain.outbox.model.PaymentEventPayload;
import com.food.ordering.system.order.service.domain.outbox.model.RestaurantEventMessage;
import com.food.ordering.system.order.service.domain.outbox.model.RestaurantEventPayload;
import com.food.ordering.system.valueobject.ItemMessage;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMessagingMapper {
    private final ObjectMapper objectMapper;

    public OrderMessagingMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public PaymentRequestMessage paymentEventMessageToPaymentRequestMessage(PaymentEventMessage message){
        PaymentEventPayload payload = toPaymentPayload(message.getPayload());
        return PaymentRequestMessage.builder()
                .eventId(message.getEventId())
                .createdAt(message.getCreatedAt())
                .orderId(payload.getOrderId())
                .price(payload.getPrice())
                .customerId(payload.getCustomerId())
                .orderStatus(payload.getOrderStatus())
                .build();
    }

    // Mapping: kafka message <-> dto message
    public PaymentResponse paymentResponseMessageToPaymentResponse(PaymentResponseMessage message){
        return PaymentResponse.builder()
                .paymentId(message.getPaymentId())
                .orderId(message.getOrderId())
                .failureMessage(message.getFailureMessages())
                .build();
    }

    public RestaurantApproveMessage restaurantEventMessageToRestaurantApproveMessage(RestaurantEventMessage message){
        RestaurantEventPayload payload = toRestaurantPayload(message.getPayload());
        return RestaurantApproveMessage.builder()
                .eventId(message.getEventId())
                .createdAt(message.getCreatedAt())
                .restaurantId(payload.getRestaurantId())
                .orderId(payload.getOrderId())
                .items(payload.getItems())
                .orderStatus(payload.getOrderStatus())
                .build();
    }

    public RestaurantResponse retaurantResponseMessageToRestaurantResponse(RestaurantResponseMessage message){
        return RestaurantResponse.builder()
                .orderApprovalId(message.getOrderApprovalId())
                .orderApprovalStatus(message.getOrderApprovalStatus())
                .orderId(message.getOrderId())
                .failureMessages(message.getFailureMessages())
                .build();
    }

    private PaymentEventPayload toPaymentPayload(String payloadString) {
        try {
            return objectMapper.readValue(payloadString, PaymentEventPayload.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private RestaurantEventPayload toRestaurantPayload(String payloadString) {
        try {
            return objectMapper.readValue(payloadString, RestaurantEventPayload.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
