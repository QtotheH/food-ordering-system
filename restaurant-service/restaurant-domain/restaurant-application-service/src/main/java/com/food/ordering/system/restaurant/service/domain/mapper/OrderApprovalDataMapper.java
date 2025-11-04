package com.food.ordering.system.restaurant.service.domain.mapper;

import com.food.ordering.system.restaurant.service.domain.dto.approveOrder.OrderApprovalCommand;
import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import com.food.ordering.system.restaurant.service.domain.entity.OrderDetail;
import com.food.ordering.system.restaurant.service.domain.entity.Product;
import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.OrderStatus;

import java.util.UUID;
import java.util.stream.Collectors;

public class OrderApprovalDataMapper {
    public OrderApproval orderApprovalCommandToOrderApproval(OrderApprovalCommand command) {
        OrderDetail orderDetail = OrderDetail.builder()
                .orderId(UUID.fromString(command.getOrderId()))
                .products(command.getProducts().stream().map(
                                product -> Product.builder()
                                        .id(product.getId())
                                        .quantity(product.getQuantity())
                                        .build())
                        .collect(Collectors.toList()))
                .price(new Money(command.getPrice()))
                .orderStatus(OrderStatus.valueOf(command.getOrderStatus().name()))
                .build();

        return OrderApproval.builder()
                .id(UUID.fromString(command.getId()))
                .orderId(UUID.fromString(command.getOrderId()))
                .restaurantId(UUID.fromString(command.getRestaurantId()))
                .orderDetail(orderDetail)
                .build();
    }
}
