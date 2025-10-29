package com.food.ordering.system.restaurant.service.domain.core.exception;

public class DomainException extends RuntimeException{
    public DomainException(String message){
        super(message);
    }
}
