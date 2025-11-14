package com.food.ordering.system.order.service.domain.handler;

import com.food.ordering.system.order.service.domain.dto.message.PaymentResponse;
import com.food.ordering.system.order.service.domain.handler.saga.PaymentCancelledHandler;
import com.food.ordering.system.order.service.domain.handler.saga.PaymentCompletedHandler;
import com.food.ordering.system.order.service.domain.handler.saga.PaymentFailedHandler;
import com.food.ordering.system.order.service.domain.ports.input.listener.PaymentResponseMessageListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentResponseMessageListenerImpl implements PaymentResponseMessageListener {
    private final PaymentCompletedHandler paymentCompletedHandler;
    private final PaymentFailedHandler paymentFailedHandler;
    private final PaymentCancelledHandler paymentCancelledHandler;

    public PaymentResponseMessageListenerImpl(PaymentCompletedHandler paymentCompletedHandler, PaymentFailedHandler paymentFailedHandler, PaymentCancelledHandler paymentCancelledHandler) {
        this.paymentCompletedHandler = paymentCompletedHandler;
        this.paymentFailedHandler = paymentFailedHandler;
        this.paymentCancelledHandler = paymentCancelledHandler;
    }

    @Override
    public void paymentCompleted(PaymentResponse response){
        paymentCompletedHandler.handleOrderPaymentCompleted(response);
    }

    @Override
    public void paymentFailed(PaymentResponse response){
        paymentFailedHandler.handleOrderPaymentFailed(response);
    }

    @Override
    public void paymentCancelled(PaymentResponse response) {
        paymentCancelledHandler.handleOrderPaymentCancelled(response);
    }
}

