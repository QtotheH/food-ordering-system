package com.food.ordering.system.kafka.message;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class PaymentRequestMessage extends BaseMessage<PaymentRequestPayload> {
    public PaymentRequestMessage(PaymentRequestPayload payload){
        super(payload);
    }
}
