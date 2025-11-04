package com.food.ordering.system.order.service.domain.handler;

import com.food.ordering.system.order.service.domain.dto.message.PaymentResponse;
import com.food.ordering.system.order.service.domain.ports.input.listener.PaymentResponseMessageListener;

public class PaymentResponseMessageListenerImpl implements PaymentResponseMessageListener {
    @Override
    public void approveOrder(PaymentResponse paymentResponse){

    }
}
