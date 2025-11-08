package com.food.ordering.system.kafka.message;

public class RestaurantApproveMessage extends BaseMessage<RestaurantApprovePayload> {
    public RestaurantApproveMessage(RestaurantApprovePayload payload){
        super(payload);
    }
}
