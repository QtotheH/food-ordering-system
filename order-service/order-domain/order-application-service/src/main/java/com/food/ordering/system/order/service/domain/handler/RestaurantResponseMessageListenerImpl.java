package com.food.ordering.system.order.service.domain.handler;

import com.food.ordering.system.order.service.domain.dto.message.RestaurantResponse;
import com.food.ordering.system.order.service.domain.handler.saga.OrderApprovedHandler;
import com.food.ordering.system.order.service.domain.handler.saga.OrderRejectedHandler;
import com.food.ordering.system.order.service.domain.ports.input.listener.RestaurantResponseMessageListener;
import org.springframework.stereotype.Service;

@Service
public class RestaurantResponseMessageListenerImpl implements RestaurantResponseMessageListener {
    private final OrderApprovedHandler orderApprovedHandler;
    private final OrderRejectedHandler orderRejectedHandler;

    public RestaurantResponseMessageListenerImpl(OrderApprovedHandler orderApprovedHandler, OrderRejectedHandler orderRejectedHandler) {
        this.orderApprovedHandler = orderApprovedHandler;
        this.orderRejectedHandler = orderRejectedHandler;
    }

    @Override
    public void orderApproved(RestaurantResponse response) {
        orderApprovedHandler.handleOrderApproved(response);
    }

    @Override
    public void orderRejected(RestaurantResponse response) {
        orderRejectedHandler.handleOrderRejected(response);
    }
}
