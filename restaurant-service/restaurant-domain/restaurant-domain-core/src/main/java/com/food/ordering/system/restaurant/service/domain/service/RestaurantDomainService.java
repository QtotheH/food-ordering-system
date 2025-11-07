package com.food.ordering.system.restaurant.service.domain.service;



import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovalEvent;

import java.util.List;
import java.util.Optional;

public interface RestaurantDomainService {
    OrderApprovalEvent validateAndInitiateOrderApproval(OrderApproval orderApproval,
                                                        Optional<Restaurant> restaurant,
                                                        List<String> failureMessages);
}
