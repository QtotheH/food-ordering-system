package com.food.ordering.system.order.service.container.config;

import com.food.ordering.system.order.service.domain.service.OrderDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {
    @Bean
    public OrderDomainService orderDomainService(){
        return new OrderDomainService();
    }
}
