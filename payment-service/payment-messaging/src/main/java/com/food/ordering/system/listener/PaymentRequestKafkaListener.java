package com.food.ordering.system.listener;

import com.food.ordering.system.dto.PaymentRequest;
import com.food.ordering.system.kafka.message.PaymentRequestMessage;
import com.food.ordering.system.mapper.PaymentMessagingMapper;
import com.food.ordering.system.ports.input.PaymentRequestMessageListener;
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
    public void consume(PaymentRequestMessage paymentRequestEvent) {
        PaymentRequest paymentRequest = mapper.paymentRequestMessageToPaymentRequest(paymentRequestEvent);
        if(paymentRequestEvent.getPayload().getOrderStatus() == OrderStatus.PENDING)
            paymentRequestMessageListener.completePayment(paymentRequest);
        else if(paymentRequestEvent.getPayload().getOrderStatus() == OrderStatus.CANCELLING)
            paymentRequestMessageListener.cancelPayment(paymentRequest);
        log.info(String.format("Received: " + paymentRequestEvent));
    }
}
