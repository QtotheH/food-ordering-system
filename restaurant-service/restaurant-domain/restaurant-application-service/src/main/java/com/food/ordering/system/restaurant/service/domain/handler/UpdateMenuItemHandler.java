package com.food.ordering.system.restaurant.service.domain.handler;

import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.entity.MenuItem;
import com.food.ordering.system.restaurant.service.domain.exception.MenuItemDomainException;
import com.food.ordering.system.restaurant.service.domain.mapper.MenuItemDataMapper;
import com.food.ordering.system.restaurant.service.domain.ports.output.MenuItemRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UpdateMenuItemHandler {
    private final MenuItemDataMapper mapper;
    private final MenuItemRepository repository;

    public UpdateMenuItemHandler(MenuItemDataMapper mapper, MenuItemRepository repository) {
        this.mapper = mapper;
        this.repository = repository;
    }

    public UpdateMenuItemResponse updateMenuItem(UpdateMenuItemCommand updateMenuItemCommand) {
        MenuItem menuItem = mapper.updateMenuItemCommandToMenuItem(updateMenuItemCommand);

        if(repository.isExist(menuItem.getId()) == null) {
            throw new MenuItemDomainException(
                    "Can't find any Menu Item with ID: " + menuItem.getId());
        } else {
            // kiểm tra trùng tên
            Optional<MenuItem> optionalMenuItem = Optional.ofNullable(
                    repository.findByNameAndRestaurantId(menuItem.getName(), menuItem.getRestaurantId())
            );

            // bước này để tránh tự trùng với chính mình, quên làm ở cái repository bước kiểm tra thêm id của menu item
            // nên tui làm đây luôn
            if (optionalMenuItem.isPresent() &&
                    !optionalMenuItem.get().getId().equals(menuItem.getId())) {
                throw new MenuItemDomainException(
                        "Menu item with name '" + menuItem.getName() + "' already exists");
            }

            MenuItem menuSaved = repository.save(menuItem);

            return mapper.menuItemToUpdateMenuItemResponse(menuSaved, "Update Menu Item successfully");
        }
    }
}
