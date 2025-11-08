package com.food.ordering.system.restaurant.service.domain.dto.create;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Builder
@Getter
public class CreateMenuItemResponse {
    private final UUID restaurantId;
    private final List<MenuItem> menuItems;
    private String message;
}
