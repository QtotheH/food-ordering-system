package com.food.ordering.system.restaurant.service.application.service.port.input;

import com.food.ordering.system.restaurant.service.application.service.dto.RestaurantApprovalReq;

public interface RestaurantApplicationService {
    public void approveOrder(RestaurantApprovalReq request);
}
