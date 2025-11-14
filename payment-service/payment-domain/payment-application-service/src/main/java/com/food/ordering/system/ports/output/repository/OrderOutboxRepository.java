package com.food.ordering.system.ports.output.repository;

import com.food.ordering.system.outbox.model.PaymentResponseEventMessage;

import java.util.List;

public interface OrderOutboxRepository {
    void save(PaymentResponseEventMessage message);
    List<PaymentResponseEventMessage> findUnprocessedMessages();
    void processEventMessage(PaymentResponseEventMessage message);
}
