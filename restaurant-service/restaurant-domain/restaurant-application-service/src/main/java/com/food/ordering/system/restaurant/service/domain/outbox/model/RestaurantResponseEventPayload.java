package com.food.ordering.system.restaurant.service.domain.outbox.model;

import com.food.ordering.system.valueobject.OrderApprovalStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class RestaurantResponseEventPayload {
    private UUID orderApprovalId;
    private UUID orderId;
    private OrderApprovalStatus orderApprovalStatus;
    private List<String> failureMessages;
}
