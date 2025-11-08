package com.food.ordering.system.restaurant.service.domain.ports.input.listener;

import com.food.ordering.system.restaurant.service.domain.dto.message.OrderApprovalRequest;

public interface RestaurantApproveMessageListener {
    void approveOrder(OrderApprovalRequest command);
}
