package com.food.ordering.system.kafka.message;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@NoArgsConstructor
public abstract class BaseMessage<T> {
    private UUID messageId;
    private T payload; // store data

    protected BaseMessage(T payload){
        messageId = UUID.randomUUID();
        this.payload = payload;
    }
}
