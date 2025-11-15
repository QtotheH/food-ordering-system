package com.food.ordering.system.restaurant.service.domain.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.dto.create.MenuItem;
import com.food.ordering.system.restaurant.service.domain.dto.message.Item;
import com.food.ordering.system.restaurant.service.domain.dto.message.OrderApprovalRequest;
import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import com.food.ordering.system.restaurant.service.domain.entity.Product;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovalEvent;
import com.food.ordering.system.restaurant.service.domain.outbox.model.RestaurantResponseEventMessage;
import com.food.ordering.system.restaurant.service.domain.outbox.model.RestaurantResponseEventPayload;
import com.food.ordering.system.restaurant.service.domain.valueobject.OrderItem;
import com.food.ordering.system.valueobject.Money;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class RestaurantDataMapper {
    private final ObjectMapper objectMapper;

    public RestaurantDataMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public OrderApproval orderApprovalRequestToOrderApproval(OrderApprovalRequest request){
        return OrderApproval.builder()
                .orderId(request.getOrderId())
                .restaurantId(request.getRestaurantId())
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
                .message(message)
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

    public RestaurantResponseEventMessage orderApprovalEventToRestaurantResponseEventMessage(OrderApprovalEvent event){
        OrderApproval orderApproval = event.getOrderApproval();
        RestaurantResponseEventPayload payload = RestaurantResponseEventPayload.builder()
                .orderApprovalId(orderApproval.getId())
                .orderApprovalStatus(orderApproval.getOrderApprovalStatus())
                .orderId(orderApproval.getOrderId())
                .failureMessages(event.getFailureMessages())
                .build();
        return RestaurantResponseEventMessage.builder()
                .eventId(event.getEventId())
                .payload(createdRestaurantResponserPayload(payload))
                .createdAt(event.getCreatedAt())
                .build();
    }

    private String createdRestaurantResponserPayload(RestaurantResponseEventPayload payload){
        try{
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public Product updateMenuItemCommandToProduct(UpdateMenuItemCommand command){
        return Product.builder()
                .restaurantId(command.getRestaurantId())
                .id(command.getId())
                .name(command.getName())
                .price(new Money(command.getPrice()))
                .quantity(command.getQuantity())
                .build();
    }

    public UpdateMenuItemResponse menuItemToUpdateMenuItemResponse(Product product, String message){
        return UpdateMenuItemResponse.builder()
                .name(product.getName())
                .price(product.getPrice().getAmount())
                .quantity(product.getQuantity())
                .message(message)
                .build();
    }
}
