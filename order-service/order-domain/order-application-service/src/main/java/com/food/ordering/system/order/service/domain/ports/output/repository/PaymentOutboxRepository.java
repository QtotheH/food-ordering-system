package com.food.ordering.system.order.service.domain.ports.output.repository;

import com.food.ordering.system.order.service.domain.outbox.model.PaymentEventMessage;

import java.util.List;

public interface PaymentOutboxRepository {
    void save(PaymentEventMessage message);
    List<PaymentEventMessage> findUnprocessedMessages();
    void processEventMessage(PaymentEventMessage message);
}
