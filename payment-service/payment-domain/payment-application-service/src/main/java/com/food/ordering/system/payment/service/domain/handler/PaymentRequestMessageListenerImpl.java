package com.food.ordering.system.payment.service.domain.handler;

import com.food.ordering.system.payment.service.domain.dto.PaymentRequest;
import com.food.ordering.system.payment.service.domain.ports.input.PaymentRequestMessageListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentRequestMessageListenerImpl implements PaymentRequestMessageListener {
    private final CompletePaymentHandler completePaymentHandler;
    private final CancelPaymentHandler cancelPaymentHandler;

    public PaymentRequestMessageListenerImpl(CompletePaymentHandler completePaymentHandler, CancelPaymentHandler cancelPaymentHandler) {
        this.completePaymentHandler = completePaymentHandler;
        this.cancelPaymentHandler = cancelPaymentHandler;
    }

    @Override
    public void completePayment(PaymentRequest paymentRequest) {
        completePaymentHandler.completePayment(paymentRequest);
    }

    @Override
    public void cancelPayment(PaymentRequest paymentRequest) {
        cancelPaymentHandler.cancelPayment(paymentRequest);
    }
}

