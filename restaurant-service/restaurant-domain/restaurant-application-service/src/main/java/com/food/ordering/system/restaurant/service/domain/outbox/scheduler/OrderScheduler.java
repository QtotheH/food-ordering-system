package com.food.ordering.system.restaurant.service.domain.outbox.scheduler;

import com.food.ordering.system.restaurant.service.domain.outbox.model.RestaurantResponseEventMessage;
import com.food.ordering.system.restaurant.service.domain.ports.output.publisher.RestaurantResponseMessagePublisher;
import com.food.ordering.system.restaurant.service.domain.ports.output.repository.OrderOutboxRepository;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@EnableScheduling
public class OrderScheduler {
    private final OrderOutboxRepository repository;
    private final RestaurantResponseMessagePublisher publisher;

    public OrderScheduler(OrderOutboxRepository repository, RestaurantResponseMessagePublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @Scheduled(fixedRate = 5000)
    public void pollOutboxMessagesAndPublish(){
        // fetch unprocessed records
        List<RestaurantResponseEventMessage> unprocessedMessages = repository.findUnprocessedMessages();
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
