package com.food.ordering.system.restaurant.service.dataaccess.mapper;

import com.food.ordering.system.restaurant.service.dataaccess.entity.MenuItemEntity;
import com.food.ordering.system.restaurant.service.domain.entity.MenuItem;
import lombok.Builder;
import org.springframework.stereotype.Service;

@Service
public class MenuItemJpaMapper {
    public MenuItemEntity menuItemToMenuItemEntity(MenuItem menuItem) {
        return MenuItemEntity.builder()
                .id(menuItem.getId())
                .restaurantId(menuItem.getRestaurantId())
                .name(menuItem.getName())
                .price(menuItem.getPrice())
                .quantity(menuItem.getQuantity())
                .build();
    }

    public MenuItem menuItemEntityToMenuItem(MenuItemEntity menuItemEntity) {
        return MenuItem.builder()
                .id(menuItemEntity.getId())
                .restaurantId(menuItemEntity.getRestaurantId())
                .name(menuItemEntity.getName())
                .price(menuItemEntity.getPrice())
                .quantity(menuItemEntity.getQuantity())
                .build();
    }
}
