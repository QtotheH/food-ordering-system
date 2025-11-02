package com.food.ordering.system.restaurant.service.domain.handler;

import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.entity.MenuItem;
import com.food.ordering.system.restaurant.service.domain.exception.MenuItemDomainException;
import com.food.ordering.system.restaurant.service.domain.mapper.MenuItemDataMapper;
import com.food.ordering.system.restaurant.service.domain.ports.output.MenuItemRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CreateMenuItemHandler {
    private final MenuItemDataMapper mapper;
    private final MenuItemRepository repository;

    public CreateMenuItemHandler(MenuItemDataMapper mapper, MenuItemRepository repository) {
        this.mapper = mapper;
        this.repository = repository;
    }

    public CreateMenuItemResponse createMenuItem(CreateMenuItemCommand createMenuItemCommand) {
        MenuItem menuItem = mapper.createMenuItemCommandToMenuItem(createMenuItemCommand);

        // kiem tra restaurant do da co name do chua
        Optional<MenuItem> optionalMenuItem = Optional.ofNullable(repository.findByNameAndRestaurantId(menuItem.getName(), menuItem.getRestaurantId()));

        if (optionalMenuItem.isPresent()) {
            // nếu có nghĩa là đã tồn tại món ăn trùng tên trong database
            throw new MenuItemDomainException(
                    "Menu item with name '" + menuItem.getName() + "' already exists");
        }

        menuItem.initializeAndValidateMenuItem();
        MenuItem menuSaved = repository.save(menuItem);
        if(menuSaved == null) throw new MenuItemDomainException("Menu item can't be saved");

        return mapper.menuItemToCreateMenuItemResponse(menuSaved, "Create Menu Item successfully");
    }
}
