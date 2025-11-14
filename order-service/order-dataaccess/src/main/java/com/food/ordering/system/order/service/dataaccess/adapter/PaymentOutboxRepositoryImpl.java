package com.food.ordering.system.order.service.dataaccess.adapter;

import com.food.ordering.system.order.service.dataaccess.entity.outbox.PaymentOutboxEntity;
import com.food.ordering.system.order.service.dataaccess.mapper.OutboxMapper;
import com.food.ordering.system.order.service.dataaccess.repository.PaymentOutboxJpaRepository;
import com.food.ordering.system.order.service.domain.outbox.model.PaymentEventMessage;
import com.food.ordering.system.order.service.domain.ports.output.repository.PaymentOutboxRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class PaymentOutboxRepositoryImpl implements PaymentOutboxRepository {
    private final OutboxMapper mapper;
    private final PaymentOutboxJpaRepository repository;

    public PaymentOutboxRepositoryImpl(OutboxMapper mapper, PaymentOutboxJpaRepository repository) {
        this.mapper = mapper;
        this.repository = repository;
    }

    @Override
    public void save(PaymentEventMessage message) {
        PaymentOutboxEntity outbox = mapper.paymentEventMessageToPaymentOutboxEntity(message);
        repository.save(outbox);
    }

    @Override
    public List<PaymentEventMessage> findUnprocessedMessages() {
        return repository
                .findByProcessedFalse()
                .stream().map(mapper::paymentOutboxEntityToPaymentEventMessage)
                .collect(Collectors.toList());
    }

    @Override
    public void processEventMessage(PaymentEventMessage message) {
        PaymentOutboxEntity outbox = mapper.paymentEventMessageToPaymentOutboxEntity(message);
        outbox.setProcessed(true);
        repository.save(outbox);
    }
}
