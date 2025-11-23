package com.food.ordering.system.payment.service.domain.exception;

import com.food.ordering.system.exception.ResouceNotFoundException;

public class PaymentNotFoundException extends ResouceNotFoundException {
    public PaymentNotFoundException(String message) {
        super(message);
    }
}
