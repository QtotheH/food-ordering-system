package com.food.ordering.system.restaurant.service.domain.handler;

import com.food.ordering.system.restaurant.service.domain.dto.RestaurantApprovalRequest;
import com.food.ordering.system.restaurant.service.domain.ports.input.RestaurantApplicationService;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovalEvent;

public class RestaurantApplicationServiceImpl implements RestaurantApplicationService {
    private final OrderApprovalHandler orderApprovalHander;

    public RestaurantApplicationServiceImpl(OrderApprovalHandler orderApprovalHander) {
        this.orderApprovalHander = orderApprovalHander;
    }

    @Override
    public void approveOrder(RestaurantApprovalRequest request) {
        OrderApprovalEvent orderApprovalEvent =  orderApprovalHander.approveOrder(request);
//        publisher.send("restaurant-response", orderApprovalEvent);
    }
}
