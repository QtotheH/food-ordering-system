package com.food.ordering.system.restaurant.service.domain.dto.create;

import lombok.Builder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

@Builder
@Getter
public class CreateMenuItemCommand {
    @NotNull
    private final UUID restaurantId;
    @NotNull
    private final List<MenuItem> menuItems;
}
