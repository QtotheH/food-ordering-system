package com.food.ordering.system.kafka_model;

import lombok.Getter;

import java.util.UUID;

@Getter
public abstract class BaseMessage<T> {
    private final UUID eventId;
    private final T payload; // store data

    protected BaseMessage(T payload){
        eventId = UUID.randomUUID();
        this.payload = payload;
    }
}
