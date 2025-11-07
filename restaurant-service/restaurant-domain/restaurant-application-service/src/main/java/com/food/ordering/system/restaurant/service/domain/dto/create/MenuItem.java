package com.food.ordering.system.restaurant.service.domain.dto.create;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Builder
@Getter
public class MenuItem {
    private final String name;
    private final BigDecimal price;
    private final int quantity;
}
