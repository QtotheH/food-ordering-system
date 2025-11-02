package com.food.ordering.system.kafka_event;

import lombok.Getter;

@Getter
public class PaymentResponseMessage extends BaseEvent<PaymentResponsePayload>{
    public PaymentResponseMessage(PaymentResponsePayload payload){
        super(payload);
    }
}
