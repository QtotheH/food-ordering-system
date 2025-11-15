package com.food.ordering.system.restaurant.service.domain.handler;

import com.food.ordering.system.restaurant.service.domain.dto.message.OrderApprovalRequest;
import com.food.ordering.system.restaurant.service.domain.ports.input.listener.RestaurantApproveMessageListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RestaurantApproveMessageListenerImpl implements RestaurantApproveMessageListener {
    private final ApproveOrderHandler approveOrderHandler;

    public RestaurantApproveMessageListenerImpl(ApproveOrderHandler approveOrderHandler) {
        this.approveOrderHandler = approveOrderHandler;
    }

    public void approveOrder(OrderApprovalRequest request){
        approveOrderHandler.approveOrder(request);
    }
}
