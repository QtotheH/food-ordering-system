package com.food.ordering.system.restaurant.service.domain.mapper;

import com.food.ordering.system.restaurant.service.domain.dto.RestaurantApprovalRequest;
import com.food.ordering.system.restaurant.service.domain.entity.OrderDetail;
import com.food.ordering.system.restaurant.service.domain.entity.Product;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import com.food.ordering.system.valueobject.Money;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
@Builder
public class RestaurantDataMapper {
    public Restaurant restaurantApprovalRequestToRestaurant(
            RestaurantApprovalRequest request
    ) {
        List<Product> products = request.getProducts().stream().map(
                        product -> Product.builder()
                                .id(product.getId())
                                .quantity(product.getQuantity())
                                .build())
                .toList();

        OrderDetail orderDetail = OrderDetail.builder()
                .orderId(UUID.fromString(request.getOrderId()))
                .products(products)
                .price(new Money(request.getPrice()))
                .orderStatus(
                        OrderStatus.valueOf(
                                request.getOrderStatus().name()
                        )
                )
                .build();

        return Restaurant.builder()
                .id(UUID.fromString(request.getRestaurantId()))
                .orderDetail(orderDetail)
                .build();
    }
}
