package com.food.ordering.system.restaurant.service.domain.entity;

import com.food.ordering.system.restaurant.service.domain.exception.MenuItemDomainException;
import com.food.ordering.system.restaurant.service.domain.exception.RestaurantDomainException;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
@Getter
@Setter
public class MenuItem {
    private UUID id;
    private UUID restaurantId;
    private String name;
    private BigDecimal price;
    private int quantity;

    private void initializeMenuItem () {
        id = UUID.randomUUID();
    }

    private void validateMenuItem (){
        if (!isQuantityValid()) throw new RestaurantDomainException("Item quantity is invalid");
        if (!validateMenuItemPrice()) throw new RestaurantDomainException("Item price is invalid");
    }

    private boolean validateMenuItemPrice(){
        return price != null && price.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isQuantityValid(){
        return quantity > 0;
    }

    public void initializeAndValidateMenuItem() throws MenuItemDomainException {
        initializeMenuItem();
        validateMenuItem();
    }
}
