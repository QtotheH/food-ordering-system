package com.food.ordering.system.mapper;

import com.food.ordering.system.dto.PaymentRequest;
import com.food.ordering.system.entity.Payment;
import com.food.ordering.system.valueobject.Money;
import org.springframework.stereotype.Component;

// DTO <-> Entity
@Component
public class PaymentDataMapper {
    public Payment paymentRequestToPayment(PaymentRequest paymentRequest) {
        return Payment.builder()
                .orderId(paymentRequest.getOrderId())
                .customerId(paymentRequest.getCustomerId())
                .price(new Money(paymentRequest.getPrice()))
                .build();
    }
}

