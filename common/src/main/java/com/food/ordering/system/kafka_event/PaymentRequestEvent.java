package com.food.ordering.system.kafka_event;

import lombok.Getter;

@Getter
public class PaymentRequestEvent extends BaseEvent<PaymentRequestPayload>{
    public PaymentRequestEvent(PaymentRequestPayload payload){
        super(payload);
    }
}
