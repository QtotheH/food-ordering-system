package com.food.ordering.system.restaurant.service.domain.dto.message;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class Item {
    private UUID productId;
    private int quantity;
}
