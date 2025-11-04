package com.food.ordering.system.restaurant.service.dataaccess.adapter;

import com.food.ordering.system.restaurant.service.dataaccess.entity.MenuItemEntity;
import com.food.ordering.system.restaurant.service.dataaccess.mapper.MenuItemJpaMapper;
import com.food.ordering.system.restaurant.service.dataaccess.repository.MenuItemsJpaRepository;
import com.food.ordering.system.restaurant.service.domain.entity.MenuItem;
import com.food.ordering.system.restaurant.service.domain.ports.output.MenuItemRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class MenuItemsRepositoryImpl implements MenuItemRepository {

    private final MenuItemsJpaRepository menuItemsJpaRepository;
    private final MenuItemJpaMapper mapper;

    public MenuItemsRepositoryImpl(MenuItemsJpaRepository menuItemsJpaRepository, MenuItemJpaMapper mapper) {
        this.menuItemsJpaRepository = menuItemsJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public MenuItem save(MenuItem menuItem) {
        MenuItemEntity menuItemEntity = mapper.menuItemToMenuItemEntity(menuItem);

        MenuItemEntity savedEntity = menuItemsJpaRepository.save(menuItemEntity);

        return mapper.menuItemEntityToMenuItem(savedEntity);
    }

    // kiểm tra trùng trùng tên
    @Override
    public MenuItem findByNameAndRestaurantId(String name, UUID restaurantId) {
        // Kết quả trả về là Optional<MenuItemEntity> vì có thể có hoặc không có kết quả.
        Optional<MenuItemEntity> optionalEntity = menuItemsJpaRepository.findByNameAndRestaurantId(name, restaurantId);

        // kiểm tra xem Optional có dữ liệu không
        if (optionalEntity.isPresent()) {

            MenuItemEntity entity = optionalEntity.get();

            return mapper.menuItemEntityToMenuItem(entity);
        }

        return null;
    }

    @Override
    public Optional<List<MenuItem>> findByRestaurantId(UUID restaurantId) {
        List<MenuItemEntity> menuItemEntityList = menuItemsJpaRepository
                .findByRestaurantId(restaurantId);

        if (menuItemEntityList.isEmpty()) {
            return Optional.empty();
        }

        List<MenuItem> menuItems = menuItemEntityList.stream()
                .map(mapper::menuItemEntityToMenuItem)
                .collect(Collectors.toList());

        return Optional.of(menuItems);
    }

    @Override
    public MenuItem isExist (UUID id) {
        Optional<MenuItemEntity> optionalEntity = menuItemsJpaRepository.findById(id);

        if (optionalEntity.isPresent()) {

            MenuItemEntity entity = optionalEntity.get();

            return mapper.menuItemEntityToMenuItem(entity);
        }

        return null;
    }
}
