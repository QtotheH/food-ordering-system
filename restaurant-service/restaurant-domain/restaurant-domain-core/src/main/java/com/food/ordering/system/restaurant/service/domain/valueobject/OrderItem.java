package com.food.ordering.system.restaurant.service.domain.valueobject;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class OrderItem {
    private final UUID productId; // reference to ProductId in Product class
    private final int quantity;
}
