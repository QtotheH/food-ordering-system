package com.food.ordering.system.kafka.message;

public class RestaurantResponseMessage extends BaseMessage<RestaurantResponsePayload>{

    public RestaurantResponseMessage(RestaurantResponsePayload payload) {
        super(payload);
    }
}
