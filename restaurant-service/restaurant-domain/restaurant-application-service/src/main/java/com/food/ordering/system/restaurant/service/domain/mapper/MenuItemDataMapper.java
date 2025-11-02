package com.food.ordering.system.restaurant.service.domain.mapper;

import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.entity.MenuItem;
import org.springframework.stereotype.Service;

@Service
public class MenuItemDataMapper {
    public MenuItem createMenuItemCommandToMenuItem (CreateMenuItemCommand command) {
        return MenuItem.builder()
                .restaurantId(command.getRestaurantId())
                .name(command.getName())
                .price(command.getPrice())
                .quantity(command.getQuantity())
                .build();
    }

    public CreateMenuItemResponse menuItemToCreateMenuItemResponse (MenuItem menuItem, String message) {
        return CreateMenuItemResponse.builder()
                .name(menuItem.getName())
                .price(menuItem.getPrice())
                .quantity(menuItem.getQuantity())
                .message(message)
                .build();
    }

    public MenuItem updateMenuItemCommandToMenuItem (UpdateMenuItemCommand command) {
        return MenuItem.builder()
                .id(command.getId())
                .restaurantId(command.getRestaurantId())
                .name(command.getName())
                .price(command.getPrice())
                .quantity(command.getQuantity())
                .build();
    }

    public UpdateMenuItemResponse menuItemToUpdateMenuItemResponse (MenuItem menuItem, String message) {
        return UpdateMenuItemResponse.builder()
                .name(menuItem.getName())
                .price(menuItem.getPrice())
                .quantity(menuItem.getQuantity())
                .message(message)
                .build();
    }
}
