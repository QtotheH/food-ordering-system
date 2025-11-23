package com.food.ordering.system.restaurant.service.messaging.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.ordering.system.kafka.message.RestaurantResponseMessage;
import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovalEvent;
import com.food.ordering.system.restaurant.service.domain.outbox.model.RestaurantResponseEventMessage;
import com.food.ordering.system.restaurant.service.domain.outbox.model.RestaurantResponseEventPayload;
import com.food.ordering.system.valueobject.ItemMessage;
import com.food.ordering.system.kafka.message.RestaurantApproveMessage;
import com.food.ordering.system.restaurant.service.domain.dto.message.Item;
import com.food.ordering.system.restaurant.service.domain.dto.message.OrderApprovalRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class RestaurantMessagingMapper {
    private final ObjectMapper objectMapper;

    public RestaurantMessagingMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public OrderApprovalRequest restaurantApproveMessageToOrderApprovalCommand(RestaurantApproveMessage message){
        return OrderApprovalRequest.builder()
                .restaurantId(message.getRestaurantId())
                .orderId(message.getOrderId())
                .items(itemsMessageToItemDTO(message.getItems()))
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

    public RestaurantResponseMessage restaurantResponseEventMessageToRestaurantResponseMessage(RestaurantResponseEventMessage message){
        RestaurantResponseEventPayload payload = toRestaurantResponsePayload(message.getPayload());
        return RestaurantResponseMessage.builder()
                .eventId(message.getEventId())
                .createdAt(message.getCreatedAt())
                .orderApprovalId(payload.getOrderApprovalId())
                .orderId(payload.getOrderId())
                .orderApprovalStatus(payload.getOrderApprovalStatus())
                .failureMessages(payload.getFailureMessages())
                .build();
    }

    private RestaurantResponseEventPayload toRestaurantResponsePayload(String payloadString) {
        try {
            return objectMapper.readValue(payloadString, RestaurantResponseEventPayload.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
