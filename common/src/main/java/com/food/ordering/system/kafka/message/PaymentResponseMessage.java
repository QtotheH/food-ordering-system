package com.food.ordering.system.kafka.message;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class PaymentResponseMessage extends BaseMessage<PaymentResponsePayload> {
    public PaymentResponseMessage(PaymentResponsePayload payload){
        super(payload);
    }
}
