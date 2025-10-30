package com.food.ordering.system.listener;

import com.food.ordering.system.dto.PaymentRequest;
import com.food.ordering.system.kafka_event.PaymentRequestMessage;
import com.food.ordering.system.mapper.PaymentMessagingMapper;
import com.food.ordering.system.ports.input.PaymentApplicationService;
import org.springframework.kafka.annotation.KafkaListener;

public class PaymentRequestKafkaListener {
    private final PaymentApplicationService paymentApplicationService;
    private final PaymentMessagingMapper mapper;

    public PaymentRequestKafkaListener(PaymentApplicationService paymentApplicationService, PaymentMessagingMapper mapper) {
        this.paymentApplicationService = paymentApplicationService;
        this.mapper = mapper;
    }

    @KafkaListener(topics = {"payment-request"}, groupId = "payment-request")
    public void consume(PaymentRequestMessage paymentRequestEvent) {
        PaymentRequest paymentRequest = mapper.paymentRequestMessageToPaymentRequest(paymentRequestEvent);
        paymentApplicationService.completePayment(paymentRequest);
//        log.info(String.format("Received: " + paymentRequestEvent));
    }
}
