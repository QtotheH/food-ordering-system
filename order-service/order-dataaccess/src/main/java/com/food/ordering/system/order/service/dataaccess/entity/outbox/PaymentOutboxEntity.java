package com.food.ordering.system.order.service.dataaccess.entity.outbox;

import jakarta.persistence.*;
import lombok.*;

import java.time.ZonedDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "payment_outbox", schema = "order_service")
public class PaymentOutboxEntity {
    @Id
    @Column(name = "event_id", nullable = false, unique = true)
    private UUID eventId;

    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "created_at", nullable = false)
    private ZonedDateTime createdAt;

    @Column(name = "processed", nullable = false)
    private boolean processed;
}
