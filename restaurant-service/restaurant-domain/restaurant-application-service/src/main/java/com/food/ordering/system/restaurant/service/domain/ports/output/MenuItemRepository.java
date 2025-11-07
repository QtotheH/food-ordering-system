package com.food.ordering.system.restaurant.service.domain.ports.output;

import com.food.ordering.system.restaurant.service.domain.entity1.MenuItem;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MenuItemRepository {
    MenuItem save(MenuItem menuItem);

    MenuItem findByNameAndRestaurantId(String name, UUID restaurantId);

    MenuItem isExist(UUID id);
    Optional<List<MenuItem>> findByRestaurantId(UUID restaurantId);
}
