package com.food.ordering.system.order.service.domain.outbox.scheduler;

import com.food.ordering.system.order.service.domain.outbox.model.PaymentEventMessage;
import com.food.ordering.system.order.service.domain.ports.output.publisher.PaymentRequestMessagePublisher;
import com.food.ordering.system.order.service.domain.ports.output.repository.PaymentOutboxRepository;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@EnableScheduling
public class PaymentScheduler {
    private final PaymentOutboxRepository repository;
    private final PaymentRequestMessagePublisher publisher;

    public PaymentScheduler(PaymentOutboxRepository repository, PaymentRequestMessagePublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @Scheduled(fixedRate = 5000)
    public void pollOutboxMessagesAndPublish(){
        // fetch unprocessed records
        List<PaymentEventMessage> unprocessedMessages = repository.findUnprocessedMessages();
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
