package com.food.ordering.system.publisher;

import com.food.ordering.system.event.PaymentEvent;
import com.food.ordering.system.kafka.message.BaseMessage;
import com.food.ordering.system.kafka.message.PaymentResponseMessage;
import com.food.ordering.system.mapper.PaymentMessagingMapper;
import com.food.ordering.system.ports.output.publisher.CompletePaymentReponseMessagePublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CompletePaymentResponseKafkaPublisherImpl implements CompletePaymentReponseMessagePublisher {
    @Value("${spring.kafka.topics.payment-response}")
    private String topicName;

    private final PaymentMessagingMapper mapper;

    @Autowired
    KafkaTemplate<String, BaseMessage> kafkaTemplate;

    public CompletePaymentResponseKafkaPublisherImpl(PaymentMessagingMapper mapper) {
        this.mapper = mapper;
    }

    public void publish(PaymentEvent paymentEvent) {
        // Map event domain -> event message kafka
        PaymentResponseMessage message = mapper.paymentEventToPaymentResponseMessage(paymentEvent);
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
