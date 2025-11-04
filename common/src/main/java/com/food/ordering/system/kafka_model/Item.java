package com.food.ordering.system.kafka_model;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class Item {
    private final UUID productId;
    private final int quantity;
}
