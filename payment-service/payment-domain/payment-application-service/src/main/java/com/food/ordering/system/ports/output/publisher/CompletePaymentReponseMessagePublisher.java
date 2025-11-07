package com.food.ordering.system.ports.output.publisher;

import com.food.ordering.system.event.PaymentEvent;

public interface CompletePaymentReponseMessagePublisher {
    public void publish(PaymentEvent paymentEvent);
}
