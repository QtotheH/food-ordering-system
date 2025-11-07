package com.food.ordering.system.kafka.message;

import lombok.Getter;

@Getter
public class PaymentRequestMessage extends BaseMessage<PaymentRequestPayload> {
    public PaymentRequestMessage(PaymentRequestPayload payload){
        super(payload);
    }
}
