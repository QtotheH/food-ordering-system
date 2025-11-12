package com.food.ordering.system.restaurant.service.domain.entity;


import com.food.ordering.system.restaurant.service.domain.exception.RestaurantDomainException;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class Restaurant {
    // mutable
    private UUID id;

    // immutable
    private final String name;
    private final List<Product> products;

    public void initializeAndValidateProduct(List<Product> products){
        for(Product product : products) {
            product.initializeProduct();
            // quantity is valid
            if(!product.isQuantityValid())
                throw new RestaurantDomainException("Quantity is invalid");
            // price is valid
            if(!product.isPriceValid())
                throw new RestaurantDomainException("Product price is invalid");
        }
    }
}
