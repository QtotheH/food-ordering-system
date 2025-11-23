package com.food.ordering.system.payment.service.messaging.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.ordering.system.payment.service.domain.dto.PaymentRequest;
import com.food.ordering.system.kafka.message.PaymentRequestMessage;
import com.food.ordering.system.kafka.message.PaymentResponseMessage;
import com.food.ordering.system.payment.service.domain.outbox.model.PaymentResponseEventMessage;
import com.food.ordering.system.payment.service.domain.outbox.model.PaymentResponseEventPayload;
import org.springframework.stereotype.Component;

@Component
public class PaymentMessagingMapper {
    private final ObjectMapper objectMapper;

    public PaymentMessagingMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public PaymentRequest paymentRequestMessageToPaymentRequest(PaymentRequestMessage event){
        return PaymentRequest.builder()
                .orderId(event.getOrderId())
                .customerId(event.getCustomerId())
                .price(event.getPrice())
                .build();
    }

    public PaymentResponseMessage paymentResponseEventMessageToPaymentResponseMessage(PaymentResponseEventMessage message){
        PaymentResponseEventPayload payload = toPaymentResponsePayload(message.getPayload());
        return PaymentResponseMessage.builder()
                .eventId(message.getEventId())
                .createdAt(message.getCreatedAt())
                .paymentId(payload.getPaymentId())
                .orderId(payload.getOrderId())
                .paymentStatus(payload.getPaymentStatus())
                .failureMessages(payload.getFailureMessages())
                .build();
    }

    private PaymentResponseEventPayload toPaymentResponsePayload(String payloadString) {
        try {
            return objectMapper.readValue(payloadString, PaymentResponseEventPayload.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
