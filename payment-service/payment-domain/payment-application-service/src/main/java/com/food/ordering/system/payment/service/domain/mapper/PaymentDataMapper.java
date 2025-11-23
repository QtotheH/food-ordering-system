package com.food.ordering.system.payment.service.domain.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.ordering.system.payment.service.domain.dto.PaymentRequest;
import com.food.ordering.system.payment.service.domain.entity.Payment;
import com.food.ordering.system.payment.service.domain.event.PaymentEvent;
import com.food.ordering.system.payment.service.domain.outbox.model.PaymentResponseEventMessage;
import com.food.ordering.system.payment.service.domain.outbox.model.PaymentResponseEventPayload;
import com.food.ordering.system.valueobject.Money;
import org.springframework.stereotype.Component;

// DTO <-> Entity
@Component
public class PaymentDataMapper {
    private final ObjectMapper objectMapper;

    public PaymentDataMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Payment paymentRequestToPayment(PaymentRequest paymentRequest) {
        return Payment.builder()
                .orderId(paymentRequest.getOrderId())
                .customerId(paymentRequest.getCustomerId())
                .price(new Money(paymentRequest.getPrice()))
                .build();
    }

    public PaymentResponseEventMessage paymentEventToPaymentResponseEventMessage(PaymentEvent event){
        Payment payment = event.getPayment();
        PaymentResponseEventPayload payload = PaymentResponseEventPayload.builder()
                .paymentId(payment.getPaymentId())
                .orderId(payment.getOrderId())
                .paymentStatus(payment.getPaymentStatus())
                .failureMessages(event.getFailureMessage())
                .build();
        return PaymentResponseEventMessage.builder()
                .eventId(event.getEventId())
                .payload(createdPaymentResponserPayload(payload))
                .createdAt(event.getCreatedAt())
                .build();
    }

    private String createdPaymentResponserPayload(PaymentResponseEventPayload payload){
        try{
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}

