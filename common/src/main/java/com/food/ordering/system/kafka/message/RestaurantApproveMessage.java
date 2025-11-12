package com.food.ordering.system.kafka.message;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class RestaurantApproveMessage extends BaseMessage<RestaurantApprovePayload> {
    public RestaurantApproveMessage(RestaurantApprovePayload payload){
        super(payload);
    }
}
