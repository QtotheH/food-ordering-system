package com.food.ordering.system.order.service.messaging.publisher;

import com.food.ordering.system.kafka.message.PaymentRequestMessage;
import com.food.ordering.system.order.service.domain.outbox.model.PaymentEventMessage;
import com.food.ordering.system.order.service.domain.ports.output.publisher.PaymentRequestMessagePublisher;
import com.food.ordering.system.order.service.messaging.mapper.OrderMessagingMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PaymentRequestKafkaPublisherImpl implements PaymentRequestMessagePublisher {
    @Value("${spring.kafka.topics.payment-request}")
    private String topicName;

    private final OrderMessagingMapper mapper;

    KafkaTemplate<String, Object> kafkaTemplate;

    public PaymentRequestKafkaPublisherImpl(OrderMessagingMapper mapper,
                                            KafkaTemplate<String, Object> kafkaTemplate) {
        this.mapper = mapper;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(PaymentEventMessage eventMessage) {
        PaymentRequestMessage kafkaMessage = mapper.paymentEventMessageToPaymentRequestMessage(eventMessage);
        var future = kafkaTemplate.send(topicName, kafkaMessage);
        future.whenComplete((sendResult, exception) -> {
            if (exception != null) {
                future.completeExceptionally(exception);
            } else {
                future.complete(sendResult);
            }

            log.info(String.format("Payment request send to Kafka topic : %s, Object: ", topicName)+ eventMessage);
        });
    }
}
