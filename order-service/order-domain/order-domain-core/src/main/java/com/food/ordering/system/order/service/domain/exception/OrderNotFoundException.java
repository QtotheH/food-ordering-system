package com.food.ordering.system.order.service.domain.exception;

import com.food.ordering.system.exception.ResouceNotFoundException;

public class OrderNotFoundException extends ResouceNotFoundException {

    public OrderNotFoundException(String message) {
        super(message);
    }
}
