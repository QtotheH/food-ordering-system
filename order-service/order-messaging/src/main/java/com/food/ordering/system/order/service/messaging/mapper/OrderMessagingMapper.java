package com.food.ordering.system.order.service.messaging.mapper;

import com.food.ordering.system.kafka.message.*;
import com.food.ordering.system.order.service.domain.dto.message.PaymentResponse;
import com.food.ordering.system.order.service.domain.dto.message.RestaurantResponse;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.entity.OrderItem;
import com.food.ordering.system.order.service.domain.event.OrderEvent;
import com.food.ordering.system.order.service.domain.event.OrderPaidEvent;
import com.food.ordering.system.valueobject.ItemMessage;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMessagingMapper {
    public PaymentRequestMessage orderEventToPaymentRequestMessage(OrderEvent event){
        Order order = event.getOrder();
        PaymentRequestPayload payload = PaymentRequestPayload.builder()
                .orderId(order.getOrderId())
                .customerId(order.getCustomerId())
                .price(order.getPrice().getAmount())
                .orderStatus(order.getOrderStatus())
                .build();
        return new PaymentRequestMessage(payload);
    }

    // Mapping: kafka message <-> dto message
    public PaymentResponse paymentResponseMessageToPaymentResponse(PaymentResponseMessage message){
        PaymentResponsePayload payload = message.getPayload();
        return PaymentResponse.builder()
                .paymentId(payload.getPaymentId())
                .orderId(payload.getOrderId())
                .failureMessage(payload.getFailureMessages())
                .build();
    }

    public RestaurantApproveMessage orderPaidEventToRestaurantApproveMessage(OrderPaidEvent event){
        Order order = event.getOrder();
        RestaurantApprovePayload payload = RestaurantApprovePayload.builder()
                .restaurantId(order.getRestaurantId())
                .orderStatus(order.getOrderStatus())
                .orderId(order.getOrderId())
                .items(orderItemsToItemsMessage(order.getItems()))
                .build();
        return new RestaurantApproveMessage(payload);
    }

    private List<ItemMessage> orderItemsToItemsMessage(List<OrderItem> orderItems){
        return orderItems.stream().map(
                orderItem -> ItemMessage.builder()
                        .productId(orderItem.getProductId())
                        .quantity(orderItem.getQuantity())
                        .build()
        ).collect(Collectors.toList());
    }

    public RestaurantResponse retaurantResponseMessageToRestaurantResponse(RestaurantResponseMessage message){
        RestaurantResponsePayload payload = message.getPayload();
        return RestaurantResponse.builder()
                .orderApprovalId(payload.getOrderApprovalId())
                .orderApprovalStatus(payload.getOrderApprovalStatus())
                .orderId(payload.getOrderId())
                .failureMessages(payload.getFailureMessages())
                .build();
    }
}
