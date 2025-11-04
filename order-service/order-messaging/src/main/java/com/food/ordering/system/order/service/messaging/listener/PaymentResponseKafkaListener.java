package com.food.ordering.system.order.service.messaging.listener;

import com.food.ordering.system.kafka_model.PaymentRequestMessage;
import com.food.ordering.system.kafka_model.PaymentResponseMessage;
import com.food.ordering.system.order.service.domain.ports.input.listener.PaymentResponseMessageListener;
import com.food.ordering.system.order.service.messaging.mapper.OrderMessagingMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PaymentResponseKafkaListener {
    private final PaymentResponseMessageListener listener;
    private final OrderMessagingMapper mapper;

    public PaymentResponseKafkaListener(PaymentResponseMessageListener listener, OrderMessagingMapper mapper) {
        this.listener = listener;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "${spring.kafka.topics.payment-response}", groupId = "order-service")
    public void consume(PaymentResponseMessage paymentResponseEvent) {
        PaymentRequest paymentRequest = mapper.paymentRequestMessageToPaymentRequest(paymentRequestEvent);
        paymentRequestMessageListener.completePayment(paymentRequest);
        log.info(String.format("Received: " + paymentRequestEvent));
    }
}
