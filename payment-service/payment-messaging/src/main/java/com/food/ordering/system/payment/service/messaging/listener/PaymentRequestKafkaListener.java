package com.food.ordering.system.payment.service.messaging.listener;

import com.food.ordering.system.payment.service.domain.dto.PaymentRequest;
import com.food.ordering.system.kafka.message.PaymentRequestMessage;
import com.food.ordering.system.payment.service.messaging.mapper.PaymentMessagingMapper;
import com.food.ordering.system.payment.service.domain.ports.input.PaymentRequestMessageListener;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PaymentRequestKafkaListener {
    private final PaymentRequestMessageListener paymentRequestMessageListener;
    private final PaymentMessagingMapper mapper;

    public PaymentRequestKafkaListener(PaymentRequestMessageListener paymentRequestMessageListener, PaymentMessagingMapper mapper) {
        this.paymentRequestMessageListener = paymentRequestMessageListener;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "${spring.kafka.topics.payment-request}", groupId = "payment-service")
    public void consume(PaymentRequestMessage message) {
        PaymentRequest paymentRequest = mapper.paymentRequestMessageToPaymentRequest(message);
        if(message.getOrderStatus() == OrderStatus.PENDING)
            paymentRequestMessageListener.completePayment(paymentRequest);
        else if(message.getOrderStatus() == OrderStatus.CANCELLING)
            paymentRequestMessageListener.cancelPayment(paymentRequest);
        log.info(String.format("Received: " + message));
    }
}
