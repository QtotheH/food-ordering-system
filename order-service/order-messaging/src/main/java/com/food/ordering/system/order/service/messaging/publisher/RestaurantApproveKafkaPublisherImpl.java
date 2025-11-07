package com.food.ordering.system.order.service.messaging.publisher;

import com.food.ordering.system.kafka.message.BaseMessage;
import com.food.ordering.system.kafka.message.RestaurantApproveMessage;
import com.food.ordering.system.order.service.domain.event.OrderPaidEvent;
import com.food.ordering.system.order.service.domain.ports.output.publisher.RestaurantApproveMessagePublisher;
import com.food.ordering.system.order.service.messaging.mapper.OrderMessagingMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class RestaurantApproveKafkaPublisherImpl implements RestaurantApproveMessagePublisher {
    @Value("${spring.kafka.topics.restaurant-approve}")
    private String topicName;

    private final OrderMessagingMapper mapper;

    @Autowired
    KafkaTemplate<String, BaseMessage> kafkaTemplate;

    public RestaurantApproveKafkaPublisherImpl(OrderMessagingMapper mapper) {
        this.mapper = mapper;
    }

    public void publish(OrderPaidEvent event) {
        RestaurantApproveMessage message = mapper.orderPaidEventToRestaurantApproveMessage(event);
        var future = kafkaTemplate.send(topicName, message);
        future.whenComplete((sendResult, exception) -> {
            if (exception != null) {
                future.completeExceptionally(exception);
            } else {
                future.complete(sendResult);
            }

            log.info(String.format("Order approval request send to Kafka topic : %s, Object: ", topicName)+ message);
        });
    }
}
