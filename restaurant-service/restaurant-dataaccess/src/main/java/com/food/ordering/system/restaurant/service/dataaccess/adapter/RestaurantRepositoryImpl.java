package com.food.ordering.system.restaurant.service.dataaccess.adapter;

import com.food.ordering.system.restaurant.service.dataaccess.entity.RestaurantEntity;
import com.food.ordering.system.restaurant.service.dataaccess.mapper.RestaurantJpaMapper;
import com.food.ordering.system.restaurant.service.dataaccess.repository.RestaurantJpaRepository;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.ports.output.repository.RestaurantRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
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

    @Override
    public Restaurant save(Restaurant restaurant) {
        RestaurantEntity restaurantEntity = mapper.restaurantToRestaurantEntity(restaurant);
        RestaurantEntity savedEntity = repository.save(restaurantEntity);

        return mapper.restaurantEntityToRestaurant(savedEntity);
    }
}
