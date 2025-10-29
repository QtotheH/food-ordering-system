package com.food.ordering.system.restaurant.service.application.service.port.output.repository;

import com.food.ordering.system.restaurant.service.domain.core.entity.Restaurant;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

public interface RestaurantRepository {
    public Optional<Restaurant> findRestaurantById(UUID restaurantId);
}
