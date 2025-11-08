package com.food.ordering.system.restaurant.service.domain.dto.message;

import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class OrderApprovalRequest {
    private UUID restaurantId;
    private UUID orderId;
    private OrderStatus orderStatus;
    private List<Item> items;
}