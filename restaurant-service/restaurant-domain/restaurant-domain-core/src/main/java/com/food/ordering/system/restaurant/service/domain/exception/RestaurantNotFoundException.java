package com.food.ordering.system.restaurant.service.domain.exception;

import com.food.ordering.system.exception.ResouceNotFoundException;

public class RestaurantNotFoundException extends ResouceNotFoundException {
    public RestaurantNotFoundException(String message) {
        super(message);
    }
}
