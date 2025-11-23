package com.food.ordering.system.payment.service.dataaccess.adapter;

import com.food.ordering.system.payment.service.dataaccess.entity.outbox.OrderOutboxEntity;
import com.food.ordering.system.payment.service.dataaccess.mapper.OutboxMapper;
import com.food.ordering.system.payment.service.domain.outbox.model.PaymentResponseEventMessage;
import com.food.ordering.system.payment.service.domain.ports.output.repository.OrderOutboxRepository;
import com.food.ordering.system.payment.service.dataaccess.repository.OrderOutboxJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class OrderOutboxRepositoryImpl implements OrderOutboxRepository {
    private final OutboxMapper mapper;
    private final OrderOutboxJpaRepository repository;

    public OrderOutboxRepositoryImpl(OutboxMapper mapper, OrderOutboxJpaRepository repository) {
        this.mapper = mapper;
        this.repository = repository;
    }

    @Override
    public void save(PaymentResponseEventMessage message) {
        OrderOutboxEntity outbox = mapper.paymentResponseEventMessageToOrderOutboxEntity(message);
        repository.save(outbox);
    }

    @Override
    public List<PaymentResponseEventMessage> findUnprocessedMessages() {
        return repository
                .findByProcessedFalse()
                .stream().map(mapper::orderOutboxEntityToPaymentResponseEventMessage)
                .collect(Collectors.toList());
    }

    @Override
    public void processEventMessage(PaymentResponseEventMessage message) {
        OrderOutboxEntity outbox = mapper.paymentResponseEventMessageToOrderOutboxEntity(message);
        outbox.setProcessed(true);
        repository.save(outbox);
    }
}
