package com.food.ordering.system.order.service.domain.entity;

import com.food.ordering.system.valueobject.Money;
import lombok.Getter;

import java.util.UUID;

@Getter
public class OrderItem {
    // mutual
    private long id;
    private UUID orderId;
    // immutual
    private final UUID productId;
    private final Money price;
    private final int quantity;
    private final Money subTotal;

    private OrderItem(Builder builder) {
        this.productId = builder.productId;
        this.price = builder.price;
        this.quantity = builder.quantity;
        this.subTotal = builder.subTotal;
        this.id = builder.id;
        this.orderId = builder.orderId;
    }

    public void initializeOrderItem(long id, UUID orderId){
        this.id = id;
        this.orderId = orderId;
    }

    public boolean isQuantityValid(){
        return quantity > 0;
    }

    public boolean isPriceValid(){
        return price != null && price.isGreaterThanZero();
    }

    public boolean isSubTotalValid(){
        return subTotal != null && subTotal.equals(price.multiply(quantity));
    }

    /* ================= BUILDER ================= */
    public static Builder builder(){
        return new Builder();
    }

    public static class Builder {
        private long id;
        private UUID orderId;
        private UUID productId;
        private Money price;
        private int quantity;
        private Money subTotal;


        public Builder productId(UUID productId) {
            this.productId = productId;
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


        public Builder subTotal(Money subTotal) {
            this.subTotal = subTotal;
            return this;
        }


        public Builder id(long id) {
            this.id = id;
            return this;
        }


        public Builder orderId(UUID orderId) {
            this.orderId = orderId;
            return this;
        }


        public OrderItem build() {
            return new OrderItem(this);
        }
    }
}