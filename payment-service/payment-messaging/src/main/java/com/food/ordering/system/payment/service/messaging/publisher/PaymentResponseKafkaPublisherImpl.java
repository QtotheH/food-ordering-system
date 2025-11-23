package com.food.ordering.system.payment.service.messaging.publisher;

import com.food.ordering.system.kafka.message.PaymentResponseMessage;
import com.food.ordering.system.payment.service.messaging.mapper.PaymentMessagingMapper;
import com.food.ordering.system.payment.service.domain.outbox.model.PaymentResponseEventMessage;
import com.food.ordering.system.payment.service.domain.ports.output.publisher.PaymentReponseMessagePublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PaymentResponseKafkaPublisherImpl implements PaymentReponseMessagePublisher {
    @Value("${spring.kafka.topics.payment-response}")
    private String topicName;

    private final PaymentMessagingMapper mapper;

    KafkaTemplate<String, Object> kafkaTemplate;

    public PaymentResponseKafkaPublisherImpl(PaymentMessagingMapper mapper,
                                             KafkaTemplate<String, Object> kafkaTemplate) {
        this.mapper = mapper;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(PaymentResponseEventMessage eventMessage) {
        // Map event domain -> event message kafka
        PaymentResponseMessage message = mapper.paymentResponseEventMessageToPaymentResponseMessage(eventMessage);
        var future = kafkaTemplate.send(topicName, message);
        future.whenComplete((sendResult, exception) -> {
            if (exception != null) {
                future.completeExceptionally(exception);
            } else {
                future.complete(sendResult);
            }
            log.info(String.format("Task status send to Kafka topic : %s, Object: ", topicName)+ message);
        });
    }
}
