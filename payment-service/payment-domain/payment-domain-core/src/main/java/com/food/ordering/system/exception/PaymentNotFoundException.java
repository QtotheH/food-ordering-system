package com.food.ordering.system.exception;

public class PaymentNotFoundException extends ResouceNotFoundException{
    public PaymentNotFoundException(String message) {
        super(message);
    }
}
