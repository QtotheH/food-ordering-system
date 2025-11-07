package com.food.ordering.system.mapper;

import com.food.ordering.system.kafka.message.RestaurantResponseMessage;
import com.food.ordering.system.kafka.message.RestaurantResponsePayload;
import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovalEvent;
import com.food.ordering.system.valueobject.ItemMessage;
import com.food.ordering.system.kafka.message.RestaurantApproveMessage;
import com.food.ordering.system.kafka.message.RestaurantApprovePayload;
import com.food.ordering.system.restaurant.service.domain.dto.message.Item;
import com.food.ordering.system.restaurant.service.domain.dto.message.OrderApprovalRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class RestaurantMessagingMapper {
    public OrderApprovalRequest restaurantApproveMessageToOrderApprovalCommand(RestaurantApproveMessage message){
        RestaurantApprovePayload payload = message.getPayload();
        return OrderApprovalRequest.builder()
                .restaurantId(payload.getRestaurantId())
                .orderId(payload.getOrderId())
                .items(itemsMessageToItemDTO(payload.getItems()))
                .build();
    }

    private List<Item> itemsMessageToItemDTO(List<ItemMessage> items){
        return items.stream().map(
                item -> Item.builder()
                        .productId(item.getProductId())
                        .quantity(item.getQuantity())
                        .build()
        ).collect(Collectors.toList());
    }

    public RestaurantResponseMessage orderApprovalEventToRestaurantResponseMessage(OrderApprovalEvent event){
        OrderApproval orderApproval = event.getOrderApproval();
        RestaurantResponsePayload payload = RestaurantResponsePayload.builder()
                .orderApprovalId(orderApproval.getOrderId())
                .orderId(orderApproval.getOrderId())
                .orderApprovalStatus(orderApproval.getOrderApprovalStatus())
                .failureMessages(event.getFailureMessages())
                .build();
        return new RestaurantResponseMessage(payload);
    }
}
