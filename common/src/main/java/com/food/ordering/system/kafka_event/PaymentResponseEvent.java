package com.food.ordering.system.kafka_event;

import lombok.Getter;

@Getter
public class PaymentResponseEvent extends BaseEvent<PaymentResponsePayload>{
    public PaymentResponseEvent(PaymentResponsePayload payload){
        super(payload);
    }
}
