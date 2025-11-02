package com.food.ordering.system.restaurant.service.domain.ports.output;

import com.food.ordering.system.restaurant.service.domain.entity.MenuItem;
import java.awt.*;
import java.util.UUID;

public interface MenuItemRepository {
    MenuItem save(MenuItem menuItem);

    MenuItem findByNameAndRestaurantId(String name, UUID restaurantId);

    MenuItem isExist(UUID id);
}
