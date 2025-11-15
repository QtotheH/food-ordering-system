package com.food.ordering.system.restaurant.service.domain.dto.update;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Builder
public class UpdateMenuItemCommand {
    @NotNull
    private UUID id;
    @NotNull
    private UUID restaurantId;
    @NotNull
    private String name;
    @NotNull
    private BigDecimal price;
    @NotNull
    private int quantity;
}
