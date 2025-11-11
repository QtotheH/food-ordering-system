package com.food.ordering.system.kafka.message;

import com.food.ordering.system.valueobject.OrderApprovalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantResponsePayload {
    private UUID orderApprovalId;
    private UUID orderId;
    private OrderApprovalStatus orderApprovalStatus;
    private List<String> failureMessages;
}
