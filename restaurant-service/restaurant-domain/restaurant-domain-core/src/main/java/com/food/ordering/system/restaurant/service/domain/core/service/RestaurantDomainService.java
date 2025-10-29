package com.food.ordering.system.restaurant.service.domain.core.service;

import com.food.ordering.system.restaurant.service.domain.core.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.core.event.OrderApprovalEvent;

import java.util.List;

public interface RestaurantDomainService {
    OrderApprovalEvent approveOrder(Restaurant restaurant, List<String> failureMessages);
}
