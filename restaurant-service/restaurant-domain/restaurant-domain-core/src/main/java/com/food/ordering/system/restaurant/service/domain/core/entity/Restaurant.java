package com.food.ordering.system.restaurant.service.domain.core.entity;

import com.food.ordering.system.restaurant.service.domain.core.valueobject.OrderApprovalStatus;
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
    private final OrderDetail orderDetail;

    // Mutable fields
    @Setter
    private boolean active;

    private OrderApproval orderApproval;

    public void validateOrder(List<String> failureMessages) {
        if (!this.active) {
            failureMessages.add("Restaurant is inactive!");
        }

        if (orderDetail.getOrderStatus() != OrderStatus.PAID) {
            failureMessages.add("Payment is not completed for order: " + orderDetail.getOrderId());
        }

        Money totalAmount = orderDetail.getProducts().stream().map(product -> {
            if (!product.isAvailable()) {
                failureMessages.add("Product with id: " + product.getId()
                        + " is not available");
            }
            return product.getUnitPrice().multiply(product.getQuantity());
        }).reduce(Money.ZERO, Money::add);

        if (!totalAmount.equals(orderDetail.getPrice())) {
            failureMessages.add("Price total is not correct for order: " + orderDetail.getOrderId());
        }
    }

    public void approveOrder() {
        this.orderApproval.approve();
    }

    public void rejectOrder() {
        this.orderApproval.reject();
    }

    public void initializeOrderApproval() {
        this.orderApproval = OrderApproval.builder()
                .id(UUID.randomUUID())
                .restaurantId(this.id)
                .orderId(this.getOrderDetail().getOrderId())
                .build();
    }

}

