package com.food.ordering.system.restaurant.service.application.service.dto;

import com.food.ordering.system.restaurant.service.domain.core.entity.Product;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class RestaurantApprovalReq {
    private String id;
    private String restaurantId;
    private String orderId;
    private OrderStatus orderStatus;
    private List<Product> products;
    private java.math.BigDecimal price;
    private java.time.Instant createdAt;
}