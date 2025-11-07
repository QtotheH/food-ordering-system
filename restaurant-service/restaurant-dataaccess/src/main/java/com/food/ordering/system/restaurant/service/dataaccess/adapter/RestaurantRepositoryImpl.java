package com.food.ordering.system.restaurant.service.dataaccess.adapter;

import com.food.ordering.system.restaurant.service.dataaccess.entity.RestaurantEntity;
import com.food.ordering.system.restaurant.service.dataaccess.mapper.RestaurantJpaMapper;
import com.food.ordering.system.restaurant.service.dataaccess.repository.RestaurantRepository;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;

import java.util.Optional;
import java.util.UUID;

public class RestaurantRepositoryImpl implements com.food.ordering.system.restaurant.service.domain.ports.output.repository.RestaurantRepository {
    private final RestaurantRepository repository;
    private final RestaurantJpaMapper mapper;

    public RestaurantRepositoryImpl(RestaurantRepository repository, RestaurantJpaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Restaurant> findRestaurantById(UUID restaurantId) {
        return repository.findById(restaurantId)
                .map(mapper::restaurantEntityToRestaurant);
    }

    @Override
    public Restaurant save(Restaurant restaurant) {
        RestaurantEntity restaurantEntity = mapper.restaurantToRestaurantEntity(restaurant);
        RestaurantEntity savedEntity = repository.save(restaurantEntity);

        return mapper.restaurantEntityToRestaurant(savedEntity);
    }
}
