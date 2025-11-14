package com.food.ordering.system.kafka.message;

import com.food.ordering.system.valueobject.ItemMessage;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantApproveMessage {
    private UUID eventId;
    private ZonedDateTime createdAt;
    private UUID restaurantId;
    private UUID orderId;
    private OrderStatus orderStatus;
    private List<ItemMessage> items;
}
