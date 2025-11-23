package com.food.ordering.system.restaurant.service.domain.entity;

import com.food.ordering.system.valueobject.OrderApprovalStatus;
import com.food.ordering.system.restaurant.service.domain.valueobject.OrderItem;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Getter
public class OrderApproval {
    // mutable
    private UUID id;
    @Setter
    private OrderApprovalStatus orderApprovalStatus;
    private ZonedDateTime createdAt;

    // immutable
    private final UUID restaurantId;
    private final UUID orderId;

    // not save in database
    private final List<OrderItem> items;

    private OrderApproval(Builder builder) {
        this.id = builder.id;
        this.orderApprovalStatus = builder.orderApprovalStatus;
        this.createdAt = builder.createdAt;
        this.restaurantId = builder.restaurantId;
        this.orderId = builder.orderId;
        this.items = builder.items;
    }

    public void initiateOrderApproval(){
        id = UUID.randomUUID();
        createdAt = ZonedDateTime.now();
    }

    /* ================= BUILDER ================= */

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private UUID id;
        private OrderApprovalStatus orderApprovalStatus;
        private ZonedDateTime createdAt;
        private UUID restaurantId;
        private UUID orderId;
        private List<OrderItem> items;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder orderApprovalStatus(OrderApprovalStatus status) {
            this.orderApprovalStatus = status;
            return this;
        }

        public Builder createdAt(ZonedDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder restaurantId(UUID restaurantId) {
            this.restaurantId = restaurantId;
            return this;
        }

        public Builder orderId(UUID orderId) {
            this.orderId = orderId;
            return this;
        }

        public Builder items(List<OrderItem> items) {
            this.items = items;
            return this;
        }

        public OrderApproval build() {
            return new OrderApproval(this);
        }
    }
}
