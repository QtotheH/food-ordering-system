package com.food.ordering.system.restaurant.service.domain.entity;

import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class OrderDetail {
    // Immutable fields
    private final OrderStatus orderStatus;
    private final Money price;
    private final List<Product> products;

    // Mutable fields
    private UUID orderId;
    public void validateOrderProductsInMenu(List<MenuItem> menuItems, List<String> failureMessages) {
        this.products.forEach(product -> {
            boolean exists = menuItems.stream()
                    .anyMatch(menu -> menu.getId().equals(product.getId()));
            if (!exists) {
                failureMessages.add("Product with id: " + product.getId() + " is not in the menu");
            }
        });
    }

}
