package com.food.ordering.system.restaurant.service.domain.service;

import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovalEvent;

import java.util.List;

public interface RestaurantDomainService {
    OrderApprovalEvent approveOrder(Restaurant restaurant, OrderApproval orderApproval, List<String> failureMessages);
}
