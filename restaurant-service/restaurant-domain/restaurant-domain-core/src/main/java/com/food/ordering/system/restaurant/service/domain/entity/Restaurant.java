package com.food.ordering.system.restaurant.service.domain.entity;


import com.food.ordering.system.restaurant.service.domain.exception.RestaurantDomainException;
import com.food.ordering.system.restaurant.service.domain.exception.RestaurantNotFoundException;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
public class Restaurant {
    // mutable
    private UUID id;

    // immutable
    private final String name;
    private final List<Product> products;

    private Restaurant(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.products = builder.products;
    }

    public void initializeAndValidateProduct(List<Product> products){
        for(Product product : products) {
            product.initializeProduct();
            validateProduct(product);
        }
        this.products.clear();       // nếu dùng mutable list
        this.products.addAll(products);
    }

    public void updateMenuItem(Product product){
        // find product update in productList
        Product targetProduct = products.stream()
                .filter(item -> item.getId().equals(product.getId()))
                .findAny()
                .orElseThrow(
                        () -> new RestaurantNotFoundException("Cannot find product with id : "+ product.getId())
                );
        targetProduct.updateProduct(
                product.getName(),
                product.getQuantity(),
                product.getPrice()
        );

        // validate product
        validateProduct(targetProduct);
    }

    private void validateProduct(Product product){
        // name is valid
        if(!product.isNameValid())
            throw new RestaurantDomainException("Name must not be empty");
        // quantity is valid
        if(!product.isQuantityValid())
            throw new RestaurantDomainException("Quantity must be greater than 0");
        // price is valid
        if(!product.isPriceValid())
            throw new RestaurantDomainException("Product price must be greater than 0");
    }

    /* ================= BUILDER ================= */

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private UUID id;
        private String name;
        private List<Product> products;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder products(List<Product> products) {
            this.products = products;
            return this;
        }

        public Restaurant build() {
            return new Restaurant(this);
        }
    }
}
