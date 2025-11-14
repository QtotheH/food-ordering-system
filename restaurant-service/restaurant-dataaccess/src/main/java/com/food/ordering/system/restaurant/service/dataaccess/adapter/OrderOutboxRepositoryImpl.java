package com.food.ordering.system.restaurant.service.dataaccess.adapter;

import com.food.ordering.system.restaurant.service.dataaccess.entity.outbox.OrderOutboxEntity;
import com.food.ordering.system.restaurant.service.dataaccess.mapper.OutboxMapper;
import com.food.ordering.system.restaurant.service.dataaccess.repository.OrderOutboxJpaRepository;
import com.food.ordering.system.restaurant.service.domain.outbox.model.RestaurantResponseEventMessage;
import com.food.ordering.system.restaurant.service.domain.ports.output.repository.OrderOutboxRepository;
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
    public void save(RestaurantResponseEventMessage message) {
        OrderOutboxEntity outbox = mapper.restaurantResponseEventMessageToOrderOutboxEntity(message);
        repository.save(outbox);
    }

    @Override
    public List<RestaurantResponseEventMessage> findUnprocessedMessages() {
        return repository
                .findByProcessedFalse()
                .stream().map(mapper::orderOutboxEntityToRestaurantResponseEventMessage)
                .collect(Collectors.toList());
    }

    @Override
    public void processEventMessage(RestaurantResponseEventMessage message) {
        OrderOutboxEntity outbox = mapper.restaurantResponseEventMessageToOrderOutboxEntity(message);
        outbox.setProcessed(true);
        repository.save(outbox);
    }
}
