package com.food.ordering.system.ports.input;

import com.food.ordering.system.dto.PaymentRequest;

public interface PaymentApplicationService {
    void completePayment(PaymentRequest paymentRequest);

    void cancelPayment(PaymentRequest paymentRequest);
}
