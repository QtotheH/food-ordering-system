package com.food.ordering.system.restaurant.service.dataaccess.mapper;

import com.food.ordering.system.restaurant.service.dataaccess.entity.OrderApprovalEntity;
import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import org.springframework.stereotype.Component;

@Component
public class OrderApprovalJpaMapper {
    public OrderApprovalEntity orderApprovalToOrderApprovalEntity(OrderApproval orderApproval) {
        return OrderApprovalEntity.builder()
                .restaurantId(orderApproval.getRestaurantId())
                .orderApprovalStatus(orderApproval.getOrderApprovalStatus())
                .createdAt(orderApproval.getCreatedAt())
                .id(orderApproval.getId())
                .orderId(orderApproval.getOrderId())
                .build();
    }

    public OrderApproval orderApprovalEntityToOrderApproval(OrderApprovalEntity orderApprovalEntity) {
        return OrderApproval.builder()
                .id(orderApprovalEntity.getId())
                .restaurantId(orderApprovalEntity.getRestaurantId())
                .orderId(orderApprovalEntity.getOrderId())
                .orderApprovalStatus(orderApprovalEntity.getOrderApprovalStatus())
                .createdAt(orderApprovalEntity.getCreatedAt())
                .build();
    }
}
