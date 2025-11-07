package com.food.ordering.system.restaurant.service.domain.mapper;

import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.dto.create.MenuItem;
import com.food.ordering.system.restaurant.service.domain.dto.message.Item;
import com.food.ordering.system.restaurant.service.domain.dto.message.OrderApprovalRequest;
import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import com.food.ordering.system.restaurant.service.domain.entity.Product;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.valueobject.OrderItem;
import com.food.ordering.system.valueobject.Money;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class RestaurantDataMapper {
    public OrderApproval orderApprovalRequestToOrderApproval(OrderApprovalRequest request){
        return OrderApproval.builder()
                .orderId(request.getOrderId())
                .restaurantId(request.getRestaurantId())
                .orderStatus(request.getOrderStatus())
                .items(itemsToOrderItem(request.getItems()))
                .build();
    }

    private List<OrderItem> itemsToOrderItem(List<Item> items){
        return items.stream().map(
                itemMessage -> OrderItem.builder()
                        .productId(itemMessage.getProductId())
                        .quantity(itemMessage.getQuantity())
                        .build()
        ).collect(Collectors.toList());
    }

    public List<Product> menuItemsToProducts(List<MenuItem> menuItems, UUID restaurantId){
        return menuItems.stream().map(
                menuItem -> Product.builder()
                        .name(menuItem.getName())
                        .quantity(menuItem.getQuantity())
                        .price(new Money(menuItem.getPrice()))
                        .restaurantId(restaurantId)
                        .build()
        ).collect(Collectors.toList());
    }

    public CreateMenuItemResponse restaurantToCreateMenuItemResponse(Restaurant restaurant, String message){
        return CreateMenuItemResponse.builder()
                .restaurantId(restaurant.getId())
                .menuItems(productsToMenuItems(restaurant.getProducts()))
                .build();
    }

    private List<MenuItem> productsToMenuItems(List<Product> products){
        return products.stream().map(
                product -> MenuItem.builder()
                        .name(product.getName())
                        .price(product.getPrice().getAmount())
                        .quantity(product.getQuantity())
                        .build()
        ).collect(Collectors.toList());
    }
}
