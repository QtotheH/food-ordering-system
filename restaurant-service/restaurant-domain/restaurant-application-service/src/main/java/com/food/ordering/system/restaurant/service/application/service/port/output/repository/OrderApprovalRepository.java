package com.food.ordering.system.restaurant.service.application.service.port.output.repository;

import com.food.ordering.system.restaurant.service.domain.core.entity.OrderApproval;

public interface OrderApprovalRepository {
    public void save(OrderApproval orderApproval);
}
