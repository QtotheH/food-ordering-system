package com.food.ordering.system.restaurant.service.domain.handler;

import com.food.ordering.system.restaurant.service.domain.dto.RestaurantApprovalReq;
import com.food.ordering.system.restaurant.service.domain.ports.input.RestaurantApplicationService;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovalEvent;

public class RestaurantApplicationServiceImpl implements RestaurantApplicationService {
    private final OrderApprovalHander orderApprovalHander;

    public RestaurantApplicationServiceImpl(OrderApprovalHander orderApprovalHander) {
        this.orderApprovalHander = orderApprovalHander;
    }

    @Override
    public void approveOrder(RestaurantApprovalReq request) {
        OrderApprovalEvent orderApprovalEvent =  orderApprovalHander.approveOrder(request);
//        publisher.send("restaurant-response", orderApprovalEvent);
    }
}
