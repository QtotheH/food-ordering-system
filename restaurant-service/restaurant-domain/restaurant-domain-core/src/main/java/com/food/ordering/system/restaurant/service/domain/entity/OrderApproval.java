package com.food.ordering.system.restaurant.service.domain.entity;

import com.food.ordering.system.restaurant.service.domain.valueobject.OrderApprovalStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class OrderApproval {
    // Immutable fields
    private final UUID id;
    private final UUID restaurantId;
    private final UUID orderId;
    private final OrderDetail orderDetail;

    private OrderApprovalStatus status;

    public void approve() {
        this.status = OrderApprovalStatus.APPROVED;
    }

    public void reject() {
        this.status = OrderApprovalStatus.REJECTED;
    }

}

