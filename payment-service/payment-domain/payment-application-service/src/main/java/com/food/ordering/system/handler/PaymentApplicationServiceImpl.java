package com.food.ordering.system.handler;

import com.food.ordering.system.dto.PaymentRequest;
import com.food.ordering.system.event.PaymentEvent;
import com.food.ordering.system.ports.input.PaymentApplicationService;
import com.food.ordering.system.ports.output.publisher.PaymentEventKafkaPublisher;

public class PaymentApplicationServiceImpl implements PaymentApplicationService {

    private final CompletePaymentHandler completePaymentHandler;
    private final PaymentEventKafkaPublisher publisher;
    private final CancelPaymentHandler cancelPaymentHandler;

    public PaymentApplicationServiceImpl(CompletePaymentHandler completePaymentHandler, PaymentEventKafkaPublisher publisher, CancelPaymentHandler cancelPaymentHandler) {
        this.completePaymentHandler = completePaymentHandler;
        this.publisher = publisher;
        this.cancelPaymentHandler = cancelPaymentHandler;
    }
//    private final PaymentCompletedMessagePublisher paymentCompletedMessagePublisher;
//    private final PaymentCancelledMessagePublisher paymentCancelledMessagePublisher;
//    private final PaymentFailedMessagePublisher paymentFailedMessagePublisher;


    @Override
    public void completePayment(PaymentRequest paymentRequest) {
        PaymentEvent paymentEvent = completePaymentHandler.completePayment(paymentRequest);
        publisher.send("payment-response", paymentEvent);
    }

    @Override
    public void cancelPayment(PaymentRequest paymentRequest) {
        PaymentEvent paymentEvent = cancelPaymentHandler.cancelPayment(paymentRequest);
        publisher.send("payment-response", paymentEvent);
    }
}

