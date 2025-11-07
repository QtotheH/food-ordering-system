package com.food.ordering.system.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    @Value("${spring.kafka.topics.payment-request:}")
    private String paymentRequest;

    @Value("${spring.kafka.topics.payment-response:}")
    private String paymentResponse;

    @Value("${spring.kafka.topics.restaurant-approve:}")
    private String restaurantApprove;

    @Value("${spring.kafka.topics.restaurant-response:}")
    private String restaurantResponse;

    @Bean
    public NewTopic paymentRequestTopic(){
        return TopicBuilder.name(paymentRequest)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic restaurantApproveTopic(){
        return TopicBuilder.name(restaurantApprove)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic restaurantResponseTopic(){
        return TopicBuilder.name(restaurantResponse)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic paymentResponseTopic(){
        return TopicBuilder.name(paymentResponse)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
