package com.food.ordering.system.payment.service.container.config;

import com.food.ordering.system.payment.service.domain.service.PaymentDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {
    @Bean
    public static PaymentDomainService paymentDomainService(){
        return new PaymentDomainService();
    }
}
