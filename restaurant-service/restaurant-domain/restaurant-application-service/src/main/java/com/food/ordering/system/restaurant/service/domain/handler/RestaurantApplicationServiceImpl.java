package com.food.ordering.system.restaurant.service.domain.handler;

import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.ports.input.RestaurantApplicationService;
import org.springframework.stereotype.Service;

@Service
public class RestaurantApplicationServiceImpl implements RestaurantApplicationService {
    private final CreateMenuItemHandler createMenuItemHandler;
    private final UpdateMenuItemHandler updateMenuItemHandler;

    private RestaurantApplicationServiceImpl(CreateMenuItemHandler createMenuItemHandler, UpdateMenuItemHandler updateMenuItemHandler) {
        this.createMenuItemHandler = createMenuItemHandler;
        this.updateMenuItemHandler = updateMenuItemHandler;
    }

    @Override
    public CreateMenuItemResponse createMenuItem(CreateMenuItemCommand command) {
        return createMenuItemHandler.createMenuItem(command);
    }

    @Override
    public UpdateMenuItemResponse updateMenuItem (UpdateMenuItemCommand command) {
        return updateMenuItemHandler.updateMenuItem(command);
    }
}
