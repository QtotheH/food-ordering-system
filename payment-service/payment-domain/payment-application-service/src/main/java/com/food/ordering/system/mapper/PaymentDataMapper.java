package com.food.ordering.system.mapper;

import com.food.ordering.system.dto.PaymentRequest;
import com.food.ordering.system.entity.Payment;

// DTO <-> Entity
public class PaymentDataMapper {
    public Payment paymentRequestToPayment(PaymentRequest paymentRequest) {
        return Payment.builder()
                .orderId(paymentRequest.getOrderId())
                .customerId(paymentRequest.getCustomerId())
                .price(paymentRequest.getPrice())
                .build();
    }
}

