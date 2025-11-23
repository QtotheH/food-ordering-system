package com.food.ordering.system.payment.service.domain.ports.output.repository;

import com.food.ordering.system.payment.service.domain.outbox.model.PaymentResponseEventMessage;

import java.util.List;

public interface OrderOutboxRepository {
    void save(PaymentResponseEventMessage message);
    List<PaymentResponseEventMessage> findUnprocessedMessages();
    void processEventMessage(PaymentResponseEventMessage message);
}
