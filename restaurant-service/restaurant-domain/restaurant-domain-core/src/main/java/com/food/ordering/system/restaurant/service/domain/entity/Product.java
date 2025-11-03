package com.food.ordering.system.restaurant.service.domain.entity;

import com.food.ordering.system.restaurant.service.domain.exception.RestaurantDomainException;
import com.food.ordering.system.valueobject.Money;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class Product {
    // Immutable fields
    private final int quantity;
    private final UUID id;

    // Mutable fields
    private String name;
    private Money unitPrice;
    private boolean available;

    public void updateWithConfirmedNamePriceAndAvailability(String name, Money unitPrice, boolean available) {
        this.name = name;
        this.unitPrice = unitPrice;
        this.available = available;
    }

    public void validateQuantity() {
        if (this.quantity < 0) throw new RestaurantDomainException("Product quantity is not valid");
    }

    public void validateUnitPrice() {
        if (!this.unitPrice.isGreaterThanZero()) throw new RestaurantDomainException("Unit price is not valid");
    }

}