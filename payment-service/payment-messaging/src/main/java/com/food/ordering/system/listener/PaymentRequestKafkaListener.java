package com.food.ordering.system.listener;

import com.food.ordering.system.dto.PaymentRequest;
import com.food.ordering.system.kafka_event.PaymentRequestEvent;
import com.food.ordering.system.mapper.KafkaEventMapper;
import com.food.ordering.system.ports.input.PaymentApplicationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;

@Slf4j
public class PaymentRequestKafkaListener {
    private final PaymentApplicationService paymentApplicationService;
    private final KafkaEventMapper mapper;

    public PaymentRequestKafkaListener(PaymentApplicationService paymentApplicationService, KafkaEventMapper mapper) {
        this.paymentApplicationService = paymentApplicationService;
        this.mapper = mapper;
    }

    @KafkaListener(topics = {"payment-request"}, groupId = "payment-request")
    public void consume(PaymentRequestEvent paymentRequestEvent) {
        PaymentRequest paymentRequest = mapper.paymentRequestEventToPaymentRequest(paymentRequestEvent);
        paymentApplicationService.completePayment(paymentRequest);
        log.info(String.format("Received: " + paymentRequestEvent));
    }
}
