package com.food.ordering.system.restaurant.service.dataaccess.mapper;

import com.food.ordering.system.restaurant.service.dataaccess.entity1.OrderApprovalEntity;
import com.food.ordering.system.restaurant.service.domain.entity1.OrderApproval;

public class OrderApprovalJpaMapper {
    public OrderApprovalEntity orderApprovalToOrderApprovalEntity(OrderApproval orderApproval) {
        return OrderApprovalEntity.builder()
                .restaurantId(orderApproval.getRestaurantId())
                .status(orderApproval.getStatus())
                .id(orderApproval.getId())
                .orderId(orderApproval.getOrderId())
                .build();
    }

    public OrderApproval orderApprovalEntityToOrderApproval(OrderApprovalEntity orderApprovalEntity) {
        return OrderApproval.builder()
                .id(orderApprovalEntity.getId())
                .restaurantId(orderApprovalEntity.getRestaurantId())
                .orderId(orderApprovalEntity.getOrderId())
                .status(orderApprovalEntity.getStatus())
                .build();
    }
}
