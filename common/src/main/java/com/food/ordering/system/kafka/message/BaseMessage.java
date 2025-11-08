package com.food.ordering.system.kafka.message;

import lombok.Getter;

import java.util.UUID;

@Getter
public abstract class BaseMessage<T> {
    private final UUID messageId;
    private final T payload; // store data

    protected BaseMessage(T payload){
        messageId = UUID.randomUUID();
        this.payload = payload;
    }
}
