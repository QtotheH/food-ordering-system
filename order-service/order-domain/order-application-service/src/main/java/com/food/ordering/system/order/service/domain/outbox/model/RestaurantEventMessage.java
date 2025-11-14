package com.food.ordering.system.order.service.domain.outbox.model;

import lombok.Builder;
import lombok.Getter;

import java.time.ZonedDateTime;
import java.util.UUID;

@Getter
@Builder
public class RestaurantEventMessage {
    private UUID eventId;
    private String payload;
    private ZonedDateTime createdAt;
}
