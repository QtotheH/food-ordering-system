package com.food.ordering.system.restaurant.service.container.config;

import com.food.ordering.system.restaurant.service.domain.service.RestaurantDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {
    @Bean
    public RestaurantDomainService restaurantDomainService(){
        return new RestaurantDomainService();
    }
}
