package com.food.ordering.system.ports.output.publisher;

import com.food.ordering.system.outbox.model.PaymentResponseEventMessage;

public interface PaymentReponseMessagePublisher {
    void publish(PaymentResponseEventMessage eventMessage);
}
