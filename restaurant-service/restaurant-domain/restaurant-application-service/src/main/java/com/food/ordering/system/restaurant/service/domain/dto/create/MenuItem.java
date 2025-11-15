package com.food.ordering.system.restaurant.service.domain.dto.create;

import lombok.Builder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;

@Builder
@Getter
public class MenuItem {
    @NotNull
    private final String name;
    @NotNull
    private final BigDecimal price;
    private final int quantity;
}
