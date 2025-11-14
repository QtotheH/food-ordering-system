package com.food.ordering.system.order.service.domain.outbox.model;

import com.food.ordering.system.valueobject.ItemMessage;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class RestaurantEventPayload {
    private UUID restaurantId;
    private UUID orderId;
    private OrderStatus orderStatus;
    private List<ItemMessage> items;
}
