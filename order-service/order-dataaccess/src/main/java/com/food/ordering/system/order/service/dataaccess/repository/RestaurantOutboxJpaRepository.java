package com.food.ordering.system.order.service.dataaccess.repository;

import com.food.ordering.system.order.service.dataaccess.entity.outbox.RestaurantOutboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RestaurantOutboxJpaRepository extends JpaRepository<RestaurantOutboxEntity, UUID> {
    List<RestaurantOutboxEntity> findByProcessedFalse();
}
