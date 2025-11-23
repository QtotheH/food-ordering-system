package com.food.ordering.system.payment.service.domain.outbox.scheduler;

import com.food.ordering.system.payment.service.domain.outbox.model.PaymentResponseEventMessage;
import com.food.ordering.system.payment.service.domain.ports.output.publisher.PaymentReponseMessagePublisher;
import com.food.ordering.system.payment.service.domain.ports.output.repository.OrderOutboxRepository;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@EnableScheduling
public class OrderScheduler {
    private final OrderOutboxRepository repository;
    private final PaymentReponseMessagePublisher publisher;

    public OrderScheduler(OrderOutboxRepository repository, PaymentReponseMessagePublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @Scheduled(fixedRate = 5000)
    public void pollOutboxMessagesAndPublish(){
        // fetch unprocessed records
        List<PaymentResponseEventMessage> unprocessedMessages = repository.findUnprocessedMessages();
        // publish record to kafka
        unprocessedMessages.forEach(
                message -> {
                    try {
                        publisher.publish(message);
                        repository.processEventMessage(message);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
        );
    }
}
