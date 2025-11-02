package com.food.ordering.system.restaurant.service.dataaccess.repository;

import com.food.ordering.system.restaurant.service.dataaccess.entity.MenuItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MenuItemsJpaRepository extends JpaRepository<MenuItemEntity, UUID> {
    Optional<MenuItemEntity> findByNameAndRestaurantId(String name, UUID restaurantId);
    Optional<MenuItemEntity> findById(UUID id);
}
