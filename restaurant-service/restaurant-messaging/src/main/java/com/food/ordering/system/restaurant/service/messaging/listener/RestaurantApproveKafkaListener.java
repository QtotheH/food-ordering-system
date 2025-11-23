package com.food.ordering.system.restaurant.service.messaging.listener;

import com.food.ordering.system.kafka.message.RestaurantApproveMessage;
import com.food.ordering.system.restaurant.service.messaging.mapper.RestaurantMessagingMapper;
import com.food.ordering.system.restaurant.service.domain.dto.message.OrderApprovalRequest;
import com.food.ordering.system.restaurant.service.domain.ports.input.listener.RestaurantApproveMessageListener;
import com.food.ordering.system.valueobject.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RestaurantApproveKafkaListener {
    private final RestaurantApproveMessageListener listener;
    private final RestaurantMessagingMapper mapper;

    public RestaurantApproveKafkaListener(RestaurantApproveMessageListener listener, RestaurantMessagingMapper mapper) {
        this.listener = listener;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "${spring.kafka.topics.restaurant-approve}", groupId = "restaurant-service")
    public void consume(RestaurantApproveMessage message) {
        OrderApprovalRequest command = mapper.restaurantApproveMessageToOrderApprovalCommand(message);
        log.info(String.format("Received: " + command));
        if(message.getOrderStatus() == OrderStatus.PAID)
            listener.approveOrder(command);
    }
}
