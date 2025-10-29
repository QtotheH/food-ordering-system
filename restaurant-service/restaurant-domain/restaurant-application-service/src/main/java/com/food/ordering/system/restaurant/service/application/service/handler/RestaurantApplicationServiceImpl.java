package com.food.ordering.system.restaurant.service.application.service.handler;

import com.food.ordering.system.restaurant.service.application.service.dto.RestaurantApprovalReq;
import com.food.ordering.system.restaurant.service.application.service.port.input.RestaurantApplicationService;
import com.food.ordering.system.restaurant.service.domain.core.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.core.event.OrderApprovalEvent;

public class RestaurantApplicationServiceImpl implements RestaurantApplicationService {
    private final OrderApprovalHander orderApprovalHander;

    public RestaurantApplicationServiceImpl(OrderApprovalHander orderApprovalHander) {
        this.orderApprovalHander = orderApprovalHander;
    }

    @Override
    public void approveOrder(RestaurantApprovalReq request) {
        OrderApprovalEvent orderApprovalEvent =  orderApprovalHander.approveOrder(request);
        publisher.send("restaurant-response", orderApprovalEvent);
    }
}
