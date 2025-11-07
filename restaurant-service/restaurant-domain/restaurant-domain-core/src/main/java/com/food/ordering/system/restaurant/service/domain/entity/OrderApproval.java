package com.food.ordering.system.restaurant.service.domain.entity;

import com.food.ordering.system.valueobject.OrderApprovalStatus;
import com.food.ordering.system.restaurant.service.domain.valueobject.OrderItem;
import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class OrderApproval {
    // mutable
    private UUID id;
    private OrderApprovalStatus orderApprovalStatus;
    private ZonedDateTime createdAt;

    // immutable
    private final UUID restaurantId;
    private final UUID orderId;
    private final OrderStatus orderStatus;

    // not save in database
    private final List<OrderItem> items;

    public void initiateOrderApproval(){
        id = UUID.randomUUID();
        createdAt = ZonedDateTime.now();
    }

    public void setOrderApprovalStatus(OrderApprovalStatus status){
        orderApprovalStatus = status;
    }
}
