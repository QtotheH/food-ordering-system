package com.food.ordering.system.order.service.messaging.listener;

import com.food.ordering.system.kafka.message.PaymentResponseMessage;
import com.food.ordering.system.order.service.domain.dto.message.PaymentResponse;
import com.food.ordering.system.order.service.domain.ports.input.listener.PaymentResponseMessageListener;
import com.food.ordering.system.order.service.messaging.mapper.OrderMessagingMapper;
import com.food.ordering.system.valueobject.PaymentStatus;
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
    public void consume(PaymentResponseMessage message) {
        PaymentResponse paymentResponse = mapper.paymentResponseMessageToPaymentResponse(message);
        log.info(String.format("Received: " + paymentResponse));

        if(message.getPaymentStatus() == PaymentStatus.COMPLETED)
            listener.paymentCompleted(paymentResponse);
        else if(message.getPaymentStatus() == PaymentStatus.FAILED)
            listener.paymentFailed(paymentResponse);
        else if(message.getPaymentStatus() == PaymentStatus.CANCELLED)
            listener.paymentCancelled(paymentResponse);
    }
}
