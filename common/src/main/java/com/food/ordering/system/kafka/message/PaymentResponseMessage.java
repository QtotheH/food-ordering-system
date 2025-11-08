package com.food.ordering.system.kafka.message;

import lombok.Getter;

@Getter
public class PaymentResponseMessage extends BaseMessage<PaymentResponsePayload> {
    public PaymentResponseMessage(PaymentResponsePayload payload){
        super(payload);
    }
}
