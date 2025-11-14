package com.food.ordering.system.order.service.dataaccess.repository;

import com.food.ordering.system.order.service.dataaccess.entity.outbox.PaymentOutboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PaymentOutboxJpaRepository extends JpaRepository<PaymentOutboxEntity, UUID> {
    List<PaymentOutboxEntity> findByProcessedFalse();
}
