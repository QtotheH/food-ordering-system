package com.food.ordering.system.restaurant.service.domain.exception;

public class RestaurantNotFoundException extends DomainException{
    public RestaurantNotFoundException(String message) {
        super(message);
    }
}
