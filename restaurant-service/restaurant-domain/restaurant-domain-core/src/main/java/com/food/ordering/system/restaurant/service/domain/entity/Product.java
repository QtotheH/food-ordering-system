package com.food.ordering.system.restaurant.service.domain.entity;

import com.food.ordering.system.valueobject.Money;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
public class Product {
    // mutual
    private UUID id;
    private Money price;
    @Setter
    private int quantity;
    private String name;

    // immutual
    private final UUID restaurantId;

    private Product(Builder builder) {
        this.id = builder.id;
        this.price = builder.price;
        this.quantity = builder.quantity;
        this.name = builder.name;
        this.restaurantId = builder.restaurantId;
    }

    public void initializeProduct(){
        id = UUID.randomUUID();
    }

    public void updateProduct(String name, int quantity, Money price){
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    public boolean isNameValid() { return !name.isBlank(); }

    public boolean isQuantityValid(){
        return quantity > 0;
    }

    public boolean isPriceValid(){
        return price != null && price.isGreaterThanZero();
    }

    /* ================= BUILDER ================= */

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private UUID id;
        private Money price;
        private int quantity;
        private String name;
        private UUID restaurantId;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder price(Money price) {
            this.price = price;
            return this;
        }

        public Builder quantity(int quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder restaurantId(UUID restaurantId) {
            this.restaurantId = restaurantId;
            return this;
        }

        public Product build() {
            return new Product(this);
        }
    }
}
