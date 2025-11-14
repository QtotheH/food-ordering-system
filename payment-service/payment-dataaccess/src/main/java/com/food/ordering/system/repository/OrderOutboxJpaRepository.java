package com.food.ordering.system.repository;

import com.food.ordering.system.entity.outbox.OrderOutboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderOutboxJpaRepository extends JpaRepository<OrderOutboxEntity, UUID> {
    List<OrderOutboxEntity> findByProcessedFalse();
}
