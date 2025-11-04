package com.food.ordering.system.restaurant.service.domain.entity;

import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Builder
@Getter
public class Restaurant {
    // Immutable fields
    private final UUID id;

    // Mutable fields
    @Setter
    private boolean active;
    @Setter
    private OrderApproval orderApproval;

    public void validateRestaurant(List<String> failureMessages) {
        if (!this.active) {
            failureMessages.add("Restaurant is inactive!");
        }
    }

    public void validateOrder(List<String> failureMessages) {
        if (this.orderApproval.getOrderDetail().getOrderStatus() != OrderStatus.PAID) {
            failureMessages.add("Payment is not completed for order: " + this.orderApproval.getOrderDetail().getOrderId());
        }

        Money totalAmount = this.orderApproval.getOrderDetail().getProducts().stream().map(product -> {
            product.validateQuantity();
            product.validateUnitPrice();
            if (!product.isAvailable()) {
                failureMessages.add("Product with id: " + product.getId()
                        + " is not available");
            }
            return product.getUnitPrice().multiply(product.getQuantity());
        }).reduce(Money.ZERO, Money::add);

        if (!totalAmount.equals(this.orderApproval.getOrderDetail().getPrice())) {
            failureMessages.add("Price total is not correct for order: " + this.orderApproval.getOrderDetail().getOrderId());
        }
    }

    public void approveOrder() {
        this.orderApproval.approve();
    }

    public void rejectOrder() {
        this.orderApproval.reject();
    }

}

