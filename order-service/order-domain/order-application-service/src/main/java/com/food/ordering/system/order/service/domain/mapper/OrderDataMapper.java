package com.food.ordering.system.order.service.domain.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.ordering.system.order.service.domain.dto.Address;
import com.food.ordering.system.order.service.domain.dto.Item;
import com.food.ordering.system.order.service.domain.dto.create.CreateOrderCommand;
import com.food.ordering.system.order.service.domain.dto.create.CreateOrderResponse;
import com.food.ordering.system.order.service.domain.dto.history.OrderHistoryResponse;
import com.food.ordering.system.order.service.domain.dto.rating.RateOrderResponse;
import com.food.ordering.system.order.service.domain.dto.rating.Rating;
import com.food.ordering.system.order.service.domain.dto.statistics.StatisticsResponse;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.entity.OrderItem;
import com.food.ordering.system.order.service.domain.event.OrderEvent;
import com.food.ordering.system.order.service.domain.event.OrderPaidEvent;
import com.food.ordering.system.order.service.domain.outbox.model.PaymentEventMessage;
import com.food.ordering.system.order.service.domain.outbox.model.PaymentEventPayload;
import com.food.ordering.system.order.service.domain.outbox.model.RestaurantEventMessage;
import com.food.ordering.system.order.service.domain.outbox.model.RestaurantEventPayload;
import com.food.ordering.system.order.service.domain.valueobject.DeliveryAddress;
import com.food.ordering.system.order.service.domain.valueobject.OrderRating;
import com.food.ordering.system.valueobject.ItemMessage;
import com.food.ordering.system.valueobject.Money;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
// Mapping: DTO <-> Domain Entity
public class OrderDataMapper {
    private final ObjectMapper objectMapper;

    public OrderDataMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Order createOrderCommandToOrder(CreateOrderCommand command) {
        return Order.builder()
                .customerId(command.getCustomerId())
                .restaurantId(command.getRestaurantId())
                .price(new Money(command.getPrice()))
                .deliveryAddress(addressToDeliveryAddress(command.getAddress()))
                .items(itemsToOrderItems(command.getItems()))
                .build();
    }

    private List<OrderItem> itemsToOrderItems(
            @NotNull List<Item> orderItems) {
        return orderItems.stream().map(
                        orderItem ->
                                OrderItem.builder()
                                        .productId(orderItem.getProductId())
                                        .quantity(orderItem.getQuantity())
                                        .price(new Money(orderItem.getPrice()))
                                        .subTotal(new Money(orderItem.getSubTotal()))
                                        .build()
                )
                .collect(Collectors.toList());
    }

    private DeliveryAddress addressToDeliveryAddress(@NotNull Address address) {
        return DeliveryAddress.builder()
                .street(address.getStreet())
                .city(address.getCity())
                .postalCode(address.getPostalCode())
                .build();
    }

    public CreateOrderResponse orderToCreateOrderResponse(Order order, String message){
        return CreateOrderResponse.builder()
                .orderTrackingId(order.getTrackingId())
                .orderStatus(order.getOrderStatus())
                .message(message)
                .build();
    }

    private List<Item> orderItemsToItems(@NotNull List<OrderItem> orderItems){
        return orderItems.stream().map(
                        orderItem -> Item.builder()
                                .productId(orderItem.getProductId())
                                .quantity(orderItem.getQuantity())
                                .price(orderItem.getPrice().getAmount())
                                .subTotal(orderItem.getSubTotal().getAmount())
                                .build()
                )
                .collect(Collectors.toList());
    }

    private Address deliveryAddressToAddress(DeliveryAddress deliveryAddress){
        return Address.builder()
                .street(deliveryAddress.getStreet())
                .postalCode(deliveryAddress.getPostalCode())
                .city(deliveryAddress.getCity())
                .build();
    }

    public OrderHistoryResponse orderToHistoryOrderResponse(Order order){
        return OrderHistoryResponse.builder()
                .trackingId(order.getTrackingId())
                .restaurantId(order.getRestaurantId())
                .price(order.getPrice().getAmount())
                .items(orderItemsToItems(order.getItems()))
                .address(deliveryAddressToAddress(order.getDeliveryAddress()))
                .orderStatus(order.getOrderStatus())
                .failureMessage(order.getFailureMessages())
                .createdAt(order.getCreatedAt())
                .build();
    }

    public OrderRating ratingToOrderRating(Rating rating){
        return OrderRating.builder()
                .star(rating.getStar())
                .comment(rating.getComment())
                .build();
    }

    private Rating orderRatingToRating(OrderRating orderRating){
        return Rating.builder()
                .star(orderRating.getStar())
                .comment(orderRating.getComment())
                .build();
    }

    public RateOrderResponse ratingToRateOrderResponse(Order order, String message){
        return RateOrderResponse.builder()
                .trackingId(order.getTrackingId())
                .rating(orderRatingToRating(order.getRating()))
                .message(message)
                .build();
    }

    public StatisticsResponse statisticsToStatisticsResponse(long totalOrders, BigDecimal totalRevenue, BigDecimal avgOrderValue){
        return StatisticsResponse.builder()
                .totalOrders(totalOrders)
                .totalRevenue(totalRevenue)
                .avgOrderValue(avgOrderValue)
                .build();
    }

    public PaymentEventMessage orderEventToPaymentEventMessage(OrderEvent event){
        Order order = event.getOrder();
        PaymentEventPayload payload = PaymentEventPayload.builder()
                .orderId(order.getOrderId())
                .customerId(order.getCustomerId())
                .orderStatus(order.getOrderStatus())
                .price(order.getPrice().getAmount())
                .build();
        return PaymentEventMessage.builder()
                .eventId(event.getEventId())
                .payload(createdPaymentPayload(payload))
                .createdAt(event.getCreatedAt())
                .build();
    }

    public RestaurantEventMessage orderEventToRestaurantEventMessage(OrderPaidEvent event){
        Order order = event.getOrder();
        RestaurantEventPayload payload = RestaurantEventPayload.builder()
                .restaurantId(order.getRestaurantId())
                .orderId(order.getOrderId())
                .orderStatus(order.getOrderStatus())
                .items(orderItemsToItemMessages(order.getItems()))
                .build();
        return RestaurantEventMessage.builder()
                .eventId(event.getEventId())
                .payload(createdRestaurantPayload(payload))
                .createdAt(event.getCreatedAt())
                .build();
    }

    private List<ItemMessage> orderItemsToItemMessages(List<OrderItem> orderItems){
        return orderItems.stream().map(
                orderItem -> ItemMessage.builder()
                        .productId(orderItem.getProductId())
                        .quantity(orderItem.getQuantity())
                        .build())
                .collect(Collectors.toList());
    }

    private String createdPaymentPayload(PaymentEventPayload payload){
        try{
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private String createdRestaurantPayload(RestaurantEventPayload payload){
        try{
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}

