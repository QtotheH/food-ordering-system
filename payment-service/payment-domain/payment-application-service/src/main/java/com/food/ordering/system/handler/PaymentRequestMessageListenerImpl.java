package com.food.ordering.system.handler;

import com.food.ordering.system.dto.PaymentRequest;
import com.food.ordering.system.event.PaymentEvent;
import com.food.ordering.system.ports.input.PaymentRequestMessageListener;
import com.food.ordering.system.ports.output.publisher.CompletePaymentReponseMessagePublisher;
import org.springframework.stereotype.Service;

@Service
public class PaymentRequestMessageListenerImpl implements PaymentRequestMessageListener {
    private final CompletePaymentHandler completePaymentHandler;
    private final CompletePaymentReponseMessagePublisher publisher;
    private final CancelPaymentHandler cancelPaymentHandler;

    public PaymentRequestMessageListenerImpl(CompletePaymentHandler completePaymentHandler, CompletePaymentReponseMessagePublisher publisher, CancelPaymentHandler cancelPaymentHandler) {
        this.completePaymentHandler = completePaymentHandler;
        this.publisher = publisher;
        this.cancelPaymentHandler = cancelPaymentHandler;
    }

    @Override
    public void completePayment(PaymentRequest paymentRequest) {
        PaymentEvent paymentEvent = completePaymentHandler.completePayment(paymentRequest);
        publisher.publish(paymentEvent);
    }

    @Override
    public void cancelPayment(PaymentRequest paymentRequest) {
        PaymentEvent paymentEvent = cancelPaymentHandler.cancelPayment(paymentRequest);
        publisher.publish(paymentEvent);
    }
}

