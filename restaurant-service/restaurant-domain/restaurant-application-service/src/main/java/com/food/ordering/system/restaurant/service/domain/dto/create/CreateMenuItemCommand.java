package com.food.ordering.system.restaurant.service.domain.dto.create;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
@Getter
public class CreateMenuItemCommand {
    private UUID restaurantId;
    private String name;
    private BigDecimal price;
    private int quantity;
}
