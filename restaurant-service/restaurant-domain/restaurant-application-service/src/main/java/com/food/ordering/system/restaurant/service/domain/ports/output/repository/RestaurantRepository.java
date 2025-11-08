package com.food.ordering.system.restaurant.service.domain.ports.output.repository;

import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

public interface RestaurantRepository {
    Optional<Restaurant> findRestaurantById(UUID restaurantId);
    Restaurant save(Restaurant restaurant);
}
