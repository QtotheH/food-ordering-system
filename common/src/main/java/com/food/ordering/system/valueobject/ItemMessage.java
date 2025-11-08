package com.food.ordering.system.valueobject;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class ItemMessage {
    private final UUID productId;
    private final int quantity;
}
