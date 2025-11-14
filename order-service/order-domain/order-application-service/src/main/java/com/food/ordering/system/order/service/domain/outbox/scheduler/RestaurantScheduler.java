package com.food.ordering.system.order.service.domain.outbox.scheduler;

import com.food.ordering.system.order.service.domain.outbox.model.RestaurantEventMessage;
import com.food.ordering.system.order.service.domain.ports.output.publisher.RestaurantApproveMessagePublisher;
import com.food.ordering.system.order.service.domain.ports.output.repository.RestaurantOutboxRepository;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@EnableScheduling
public class RestaurantScheduler {
    private final RestaurantOutboxRepository repository;
    private final RestaurantApproveMessagePublisher publisher;

    public RestaurantScheduler(RestaurantOutboxRepository repository, RestaurantApproveMessagePublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @Scheduled(fixedRate = 5000)
    public void pollOutboxMessagesAndPublish(){
        // fetch unprocessed records
        List<RestaurantEventMessage> unprocessedMessages = repository.findUnprocessedMessages();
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
