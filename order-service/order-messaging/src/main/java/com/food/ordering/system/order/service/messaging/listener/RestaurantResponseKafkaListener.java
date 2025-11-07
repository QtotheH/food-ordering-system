package com.food.ordering.system.order.service.messaging.listener;

import com.food.ordering.system.kafka.message.PaymentResponsePayload;
import com.food.ordering.system.kafka.message.RestaurantResponseMessage;
import com.food.ordering.system.kafka.message.RestaurantResponsePayload;
import com.food.ordering.system.order.service.domain.dto.message.PaymentResponse;
import com.food.ordering.system.order.service.domain.dto.message.RestaurantResponse;
import com.food.ordering.system.order.service.domain.ports.input.listener.RestaurantResponseMessageListener;
import com.food.ordering.system.order.service.messaging.mapper.OrderMessagingMapper;
import com.food.ordering.system.valueobject.OrderApprovalStatus;
import com.food.ordering.system.valueobject.PaymentStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class RestaurantResponseKafkaListener {
    private final RestaurantResponseMessageListener listener;
    private final OrderMessagingMapper mapper;

    public RestaurantResponseKafkaListener(RestaurantResponseMessageListener listener, OrderMessagingMapper mapper) {
        this.listener = listener;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "${spring.kafka.topics.restaurant-response}", groupId = "order-service")
    public void consume(RestaurantResponseMessage message) {
        RestaurantResponsePayload payload = message.getPayload();
        RestaurantResponse response = mapper.retaurantResponseMessageToRestaurantResponse(message);
        log.info(String.format("Received: " + response));

        if(payload.getOrderApprovalStatus() == OrderApprovalStatus.APPROVED)
            listener.orderApproved(response);
        else listener.orderRejected(response);
    }
}
