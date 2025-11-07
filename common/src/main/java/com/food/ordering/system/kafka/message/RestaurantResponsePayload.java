package com.food.ordering.system.kafka.message;

import com.food.ordering.system.valueobject.OrderApprovalStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class RestaurantResponsePayload {
    private final UUID orderApprovalId;
    private final UUID orderId;
    private final OrderApprovalStatus orderApprovalStatus;
    private final List<String> failureMessages;
}
