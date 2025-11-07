package com.food.ordering.system.restaurant.service.domain.event;


import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

public class OrderRejectedEvent extends OrderApprovalEvent{
    public OrderRejectedEvent(OrderApproval orderApproval, ZonedDateTime createdAt, List<String> failureMessages) {
        super(orderApproval, createdAt, failureMessages);
    }
}
