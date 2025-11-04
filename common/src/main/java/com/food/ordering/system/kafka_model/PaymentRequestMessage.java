package com.food.ordering.system.kafka_model;

import lombok.Getter;

@Getter
public class PaymentRequestMessage extends BaseMessage<PaymentRequestPayload> {
    public PaymentRequestMessage(PaymentRequestPayload payload){
        super(payload);
    }
}
