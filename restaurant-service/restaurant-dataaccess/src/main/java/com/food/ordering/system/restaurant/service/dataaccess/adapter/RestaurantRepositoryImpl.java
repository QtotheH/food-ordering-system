package com.food.ordering.system.restaurant.service.dataaccess.adapter;

import com.food.ordering.system.restaurant.service.dataaccess.entity.RestaurantEntity;
import com.food.ordering.system.restaurant.service.dataaccess.mapper.RestaurantJpaMapper;
import com.food.ordering.system.restaurant.service.dataaccess.repository.RestaurantJpaRepository;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.exception.RestaurantNotFoundException;
import com.food.ordering.system.restaurant.service.domain.ports.output.repository.RestaurantRepository;

import java.util.Optional;
import java.util.UUID;

public class RestaurantRepositoryImpl implements RestaurantRepository {
    private final RestaurantJpaRepository repository;
    private final RestaurantJpaMapper mapper;

    public RestaurantRepositoryImpl(RestaurantJpaRepository repository, RestaurantJpaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Restaurant> findRestaurantById(UUID restaurantId) {
        return repository.findById(restaurantId)
                .map(mapper::restaurantEntityToRestaurant);
    }


}
