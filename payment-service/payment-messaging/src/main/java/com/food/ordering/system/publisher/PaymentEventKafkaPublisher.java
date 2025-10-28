package com.food.ordering.system.publisher;

import com.food.ordering.system.event.PaymentEvent;
import com.food.ordering.system.kafka_event.PaymentResponseEvent;
import com.food.ordering.system.mapper.KafkaEventMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PaymentEventKafkaPublisher {
    private final KafkaEventMapper mapper;

    @Autowired
    KafkaTemplate<String, PaymentResponseEvent> kafkaTemplate;

    public PaymentEventKafkaPublisher(KafkaEventMapper mapper) {
        this.mapper = mapper;
    }

    public void send(String topicName, PaymentEvent paymentEvent) {
        // Map event domain -> event message kafka
        PaymentResponseEvent event = mapper.paymentEventToPaymentResponseEvent(paymentEvent);
        var future = kafkaTemplate.send(topicName, event);
        future.whenComplete((sendResult, exception) -> {
            if (exception != null) {
                future.completeExceptionally(exception);
            } else {
                future.complete(sendResult);
            }
            log.info(String.format("Task status send to Kafka topic : %s, Object: ", topicName)+ event);
        });
    }
}
