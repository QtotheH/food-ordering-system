package com.food.ordering.system.restaurant.service.domain.event;

import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import lombok.Getter;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Getter
public abstract class OrderApprovalEvent {
    private final UUID eventId;
    private final OrderApproval orderApproval;
    private final List<String> failureMessages;
    private final ZonedDateTime createdAt;

    public OrderApprovalEvent(OrderApproval orderApproval,
                              ZonedDateTime createdAt,
                              List<String> failureMessages) {
        eventId = UUID.randomUUID();
        this.orderApproval = orderApproval;
        this.createdAt = createdAt;
        this.failureMessages = failureMessages;
    }

}
