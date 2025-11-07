package com.food.ordering.system.restaurant.service.domain.handler;

import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.ports.input.RestaurantApplicationService;
import org.springframework.stereotype.Service;

@Service
public class RestaurantApplicationServiceImpl implements RestaurantApplicationService {
    private final CreateMenuItemHandler createMenuItemHandler;

    private final RestaurantApproveMessageListenerImpl orderApprovalHander;

    private RestaurantApplicationServiceImpl(CreateMenuItemHandler createMenuItemHandler, RestaurantApproveMessageListenerImpl orderApprovalHander) {
        this.createMenuItemHandler = createMenuItemHandler;
        this.orderApprovalHander = orderApprovalHander;
    }

    @Override
    public CreateMenuItemResponse createMenuItem(CreateMenuItemCommand command) {
        return createMenuItemHandler.createMenuItem(command);
    }
}
