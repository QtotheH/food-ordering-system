package com.food.ordering.system.order.service.dataaccess.adapter;

import com.food.ordering.system.order.service.dataaccess.entity.outbox.RestaurantOutboxEntity;
import com.food.ordering.system.order.service.dataaccess.mapper.OutboxMapper;
import com.food.ordering.system.order.service.dataaccess.repository.RestaurantOutboxJpaRepository;
import com.food.ordering.system.order.service.domain.outbox.model.RestaurantEventMessage;
import com.food.ordering.system.order.service.domain.ports.output.repository.RestaurantOutboxRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class RestaurantOutboxRepositoryImpl implements RestaurantOutboxRepository {
    private final OutboxMapper mapper;
    private final RestaurantOutboxJpaRepository repository;

    public RestaurantOutboxRepositoryImpl(OutboxMapper mapper, RestaurantOutboxJpaRepository repository) {
        this.mapper = mapper;
        this.repository = repository;
    }

    @Override
    public void save(RestaurantEventMessage message) {
        RestaurantOutboxEntity outbox = mapper.restaurantEventMessageToRestaurantOutboxEntity(message);
        repository.save(outbox);
    }

    @Override
    public List<RestaurantEventMessage> findUnprocessedMessages() {
        return repository
                .findByProcessedFalse()
                .stream().map(mapper::restaurantOutboxEntityToRestaurantEventMessage)
                .collect(Collectors.toList());
    }

    @Override
    public void processEventMessage(RestaurantEventMessage message) {
        RestaurantOutboxEntity outbox = mapper.restaurantEventMessageToRestaurantOutboxEntity(message);
        outbox.setProcessed(true);
        repository.save(outbox);
    }
}
