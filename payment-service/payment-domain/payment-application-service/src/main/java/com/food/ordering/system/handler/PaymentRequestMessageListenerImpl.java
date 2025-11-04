package com.food.ordering.system.handler;

import com.food.ordering.system.dto.PaymentRequest;
import com.food.ordering.system.event.PaymentEvent;
import com.food.ordering.system.ports.input.PaymentRequestMessageListener;
import com.food.ordering.system.ports.output.publisher.PaymentReponseMessagePublisher;

public class PaymentRequestMessageListenerImpl implements PaymentRequestMessageListener {

    private final CompletePaymentHandler completePaymentHandler;
    private final PaymentReponseMessagePublisher publisher;
    private final CancelPaymentHandler cancelPaymentHandler;

    public PaymentRequestMessageListenerImpl(CompletePaymentHandler completePaymentHandler, PaymentReponseMessagePublisher publisher, CancelPaymentHandler cancelPaymentHandler) {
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
        publisher.send(paymentEvent);
    }

    @Override
    public void cancelPayment(PaymentRequest paymentRequest) {
        PaymentEvent paymentEvent = cancelPaymentHandler.cancelPayment(paymentRequest);
        publisher.send(paymentEvent);
    }
}

