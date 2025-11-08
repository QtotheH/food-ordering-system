package com.food.ordering.system.restaurant.service.domain.entity;

import com.food.ordering.system.valueobject.Money;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Builder
public class Product {
    // mutual
    private UUID id;
    private Money price;
    @Setter
    private int quantity;

    // immutual
    private final String name;
    private final UUID restaurantId;

    public void initializeProduct(){
        id = UUID.randomUUID();
    }

    public boolean isQuantityValid(){
        return quantity > 0;
    }

    public boolean isPriceValid(){
        return price != null && price.isGreaterThanZero();
    }
}
