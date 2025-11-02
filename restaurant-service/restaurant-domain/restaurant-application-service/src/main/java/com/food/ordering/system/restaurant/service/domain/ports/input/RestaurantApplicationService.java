package com.food.ordering.system.restaurant.service.domain.ports.input;

import com.food.ordering.system.restaurant.service.domain.dto.RestaurantApprovalReq;

public interface RestaurantApplicationService {
    public void approveOrder(RestaurantApprovalReq request);
}
