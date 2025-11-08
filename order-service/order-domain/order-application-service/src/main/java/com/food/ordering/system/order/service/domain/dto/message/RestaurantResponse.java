package com.food.ordering.system.order.service.domain.dto.message;

import com.food.ordering.system.valueobject.OrderApprovalStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class RestaurantResponse {
    private final UUID orderApprovalId;
    private final UUID orderId;
    private final OrderApprovalStatus orderApprovalStatus;
    private final List<String> failureMessages;
}
