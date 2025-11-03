package com.food.ordering.system.restaurant.service.dataaccess.mapper;

import com.food.ordering.system.restaurant.service.dataaccess.entity.RestaurantEntity;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;

public class RestaurantJpaMapper {
    public RestaurantEntity restaurantToRestaurantEntity(Restaurant restaurant) {
        return RestaurantEntity.builder()
                .id(restaurant.getId())
                .active(restaurant.isActive())
                .build();
    }

    public Restaurant restaurantEntityToRestaurant(RestaurantEntity restaurantEntity) {
        return Restaurant.builder()
                .id(restaurantEntity.getId())
                .active(restaurantEntity.getActive())
                .build();
    }
}
