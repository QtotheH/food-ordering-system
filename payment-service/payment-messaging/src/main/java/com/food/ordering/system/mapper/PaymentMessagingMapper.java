package com.food.ordering.system.mapper;

import com.food.ordering.system.dto.PaymentRequest;
import com.food.ordering.system.entity.Payment;
import com.food.ordering.system.event.PaymentEvent;
import com.food.ordering.system.event.PaymentFailedEvent;
import com.food.ordering.system.kafka_model.PaymentRequestMessage;
import com.food.ordering.system.kafka_model.PaymentResponseMessage;
import com.food.ordering.system.kafka_model.PaymentResponsePayload;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class PaymentMessagingMapper {
    public PaymentRequest paymentRequestMessageToPaymentRequest(PaymentRequestMessage event){
        return PaymentRequest.builder()
                .orderId(event.getPayload().getOrderId())
                .customerId(event.getPayload().getCustomerId())
                .price(event.getPayload().getPrice())
                .orderStatus(event.getPayload().getOrderStatus())
                .build();
    }

    public PaymentResponseMessage paymentEventToPaymentResponseMessage(PaymentEvent paymentEvent){
        Payment payment = paymentEvent.getPayment();
        PaymentResponsePayload payload = PaymentResponsePayload.builder()
                .paymentId(payment.getPaymentId())
                .orderId(payment.getOrderId())
                .paymentStatus(payment.getPaymentStatus())
                .failureMessage(paymentEvent.getFailureMessage())
                .build();
        return new PaymentResponseMessage(payload);
    }
}
