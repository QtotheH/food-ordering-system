package com.food.ordering.system.kafka_event;

import lombok.Getter;

@Getter
public class PaymentRequestMessage extends BaseEvent<PaymentRequestPayload>{
    public PaymentRequestMessage(PaymentRequestPayload payload){
        super(payload);
    }
}
