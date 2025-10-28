package com.food.ordering.system.ports.output.publisher;

import com.food.ordering.system.event.PaymentEvent;

public interface PaymentEventKafkaPublisher {
    public void send(String topicName, PaymentEvent paymentEvent);
}
