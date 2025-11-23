package com.food.ordering.system.payment.service.domain.ports.output.publisher;

import com.food.ordering.system.payment.service.domain.outbox.model.PaymentResponseEventMessage;

public interface PaymentReponseMessagePublisher {
    void publish(PaymentResponseEventMessage eventMessage);
}
