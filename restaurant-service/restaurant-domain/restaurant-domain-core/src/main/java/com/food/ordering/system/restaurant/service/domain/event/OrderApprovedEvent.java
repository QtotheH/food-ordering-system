package com.food.ordering.system.restaurant.service.domain.event;


import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;

import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class OrderApprovedEvent extends OrderApprovalEvent {
    public OrderApprovedEvent(OrderApproval orderApproval,
                              ZonedDateTime createdAt) {
        super(orderApproval, createdAt, Collections.emptyList());
    }
}
