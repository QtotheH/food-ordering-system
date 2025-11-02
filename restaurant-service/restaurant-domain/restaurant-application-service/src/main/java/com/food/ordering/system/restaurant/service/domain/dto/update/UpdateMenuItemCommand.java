package com.food.ordering.system.restaurant.service.domain.dto.update;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Builder
public class UpdateMenuItemCommand {
    private UUID id;
    private UUID restaurantId;
    private String name;
    private BigDecimal price;
    private int quantity;
}
