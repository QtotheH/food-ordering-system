package com.food.ordering.system.ports.output.publisher;

import com.food.ordering.system.event.PaymentEvent;

public interface PaymentKafkaPublisher {
    public void send(String topicName, PaymentEvent paymentEvent);
}
