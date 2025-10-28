package com.food.ordering.system.order.service.messaging.publisher;

import com.food.ordering.system.kafka_event.PaymentRequestEvent;
import com.food.ordering.system.order.service.domain.event.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class OrderPaymentEventKafkaPublisher {
    @Autowired
    KafkaTemplate<String, PaymentRequestEvent> kafkaTemplate;
    public void send(String topicName, PaymentRequestEvent value) {
        var future = kafkaTemplate.send(topicName, value);
        future.whenComplete((sendResult, exception) -> {
            if (exception != null) {
                future.completeExceptionally(exception);
            } else {
                future.complete(sendResult);
            }
            log.info(String.format("Task status send to Kafka topic : %s, Object: ", topicName)+ value);
        });
    }

}
