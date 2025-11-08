package com.food.ordering.system.publisher;

import com.food.ordering.system.kafka.message.BaseMessage;
import com.food.ordering.system.kafka.message.RestaurantResponseMessage;
import com.food.ordering.system.mapper.RestaurantMessagingMapper;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovalEvent;
import com.food.ordering.system.restaurant.service.domain.ports.output.publisher.RestaurantResponseMessagePublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RestaurantResponseKafkaPublisher implements RestaurantResponseMessagePublisher {
    @Value("${spring.kafka.topics.restaurant-response}")
    private String topicName;

    private final RestaurantMessagingMapper mapper;

    @Autowired
    KafkaTemplate<String, BaseMessage> kafkaTemplate;

    public RestaurantResponseKafkaPublisher(RestaurantMessagingMapper mapper) {
        this.mapper = mapper;
    }

    public void publish(OrderApprovalEvent event) {
        // Map event domain -> event message kafka
        RestaurantResponseMessage message = mapper.orderApprovalEventToRestaurantResponseMessage(event);
        var future = kafkaTemplate.send(topicName, message);
        future.whenComplete((sendResult, exception) -> {
            if (exception != null) {
                future.completeExceptionally(exception);
            } else {
                future.complete(sendResult);
            }
            log.info(String.format("Task status send to Kafka topic : %s, Object: ", topicName)+ message);
        });
    }

}
