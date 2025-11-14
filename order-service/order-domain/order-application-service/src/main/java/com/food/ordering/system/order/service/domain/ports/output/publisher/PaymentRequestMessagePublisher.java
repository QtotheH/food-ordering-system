package com.food.ordering.system.order.service.domain.ports.output.publisher;

import com.food.ordering.system.order.service.domain.outbox.model.PaymentEventMessage;

public interface PaymentRequestMessagePublisher {
    void publish(PaymentEventMessage message);
}
