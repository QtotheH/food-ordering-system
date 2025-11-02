package com.food.ordering.system.publisher;

import com.food.ordering.system.event.PaymentEvent;
import com.food.ordering.system.kafka_event.BaseEvent;
import com.food.ordering.system.kafka_event.PaymentResponseMessage;
import com.food.ordering.system.mapper.PaymentMessagingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderApprovalRequestPublisher {
    private final PaymentMessagingMapper mapper;

    @Autowired
    KafkaTemplate<String, BaseEvent> kafkaTemplate;

    public OrderApprovalRequestPublisher(PaymentMessagingMapper mapper) {
        this.mapper = mapper;
    }

    public void send(String topicName, PaymentEvent paymentEvent) {
        // Map event domain -> event message kafka
        PaymentResponseMessage event = mapper.paymentEventToPaymentResponseMessage(paymentEvent);
        var future = kafkaTemplate.send(topicName, event);
        future.whenComplete((sendResult, exception) -> {
            if (exception != null) {
                future.completeExceptionally(exception);
            } else {
                future.complete(sendResult);
            }
//            log.info(String.format("Task status send to Kafka topic : %s, Object: ", topicName)+ event);
        });
    }
}
