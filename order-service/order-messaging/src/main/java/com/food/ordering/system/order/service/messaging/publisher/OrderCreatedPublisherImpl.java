package com.food.ordering.system.order.service.messaging.publisher;

import com.food.ordering.system.kafka_event.BaseEvent;
import com.food.ordering.system.kafka_event.PaymentRequestMessage;
import com.food.ordering.system.order.service.domain.event.OrderCreatedEvent;
import com.food.ordering.system.order.service.domain.ports.output.publisher.OrderCreatedPublisher;
import com.food.ordering.system.order.service.messaging.mapper.OrderMessagingMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class OrderCreatedPublisherImpl implements OrderCreatedPublisher {
    @Value("${spring.kafka.topics.payment-request}")
    private String topicName;

    private final OrderMessagingMapper mapper;

    @Autowired
    KafkaTemplate<String, BaseEvent> kafkaTemplate;

    public OrderCreatedPublisherImpl(OrderMessagingMapper mapper) {
        this.mapper = mapper;
    }

    public void publish(OrderCreatedEvent event) {
        PaymentRequestMessage message = mapper.orderCreatedEventToPaymentRequestMessage(event);
        var future = kafkaTemplate.send(topicName, message);
        future.whenComplete((sendResult, exception) -> {
            if (exception != null) {
                future.completeExceptionally(exception);
            } else {
                future.complete(sendResult);
            }

            log.info(String.format("Payment request send to Kafka topic : %s, Object: ", topicName)+ message);
        });
    }

}
