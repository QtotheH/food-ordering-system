package com.food.ordering.system.kafka.message;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class RestaurantResponseMessage extends BaseMessage<RestaurantResponsePayload>{

    public RestaurantResponseMessage(RestaurantResponsePayload payload) {
        super(payload);
    }
}
