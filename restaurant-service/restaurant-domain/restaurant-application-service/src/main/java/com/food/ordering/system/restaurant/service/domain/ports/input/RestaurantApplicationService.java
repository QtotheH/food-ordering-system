package com.food.ordering.system.restaurant.service.domain.ports.input;

import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.dto.approveOrder.OrderApprovalCommand;

public interface RestaurantApplicationService {
    // use-case: create menu item
    CreateMenuItemResponse createMenuItem(CreateMenuItemCommand command);
    // use-case: update menu item
    UpdateMenuItemResponse updateMenuItem (UpdateMenuItemCommand command);
    
    public void approveOrder(OrderApprovalCommand command);
}
