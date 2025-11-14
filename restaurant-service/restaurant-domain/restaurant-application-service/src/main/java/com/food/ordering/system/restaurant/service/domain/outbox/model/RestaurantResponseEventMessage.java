package com.food.ordering.system.restaurant.service.domain.outbox.model;

import lombok.Builder;
import lombok.Getter;

import java.time.ZonedDateTime;
import java.util.UUID;

@Getter
@Builder
public class RestaurantResponseEventMessage {
    private UUID eventId;
    private String payload;
    private ZonedDateTime createdAt;
}
