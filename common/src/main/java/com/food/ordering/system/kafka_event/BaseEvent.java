package com.food.ordering.system.kafka_event;

import lombok.Getter;

import java.util.UUID;

@Getter
public abstract class BaseEvent<T> {
    private final UUID sagaId;
    private final T payload; // store data

    protected BaseEvent(T payload){
        sagaId = UUID.randomUUID();
        this.payload = payload;
    }
}
