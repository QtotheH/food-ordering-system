package com.food.ordering.system.order.service.domain.handler.saga;

import com.food.ordering.system.order.service.domain.dto.message.RestaurantResponse;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.event.OrderCancellingEvent;
import com.food.ordering.system.order.service.domain.exception.OrderNotFoundException;
import com.food.ordering.system.order.service.domain.ports.output.publisher.PaymentRequestMessagePublisher;
import com.food.ordering.system.order.service.domain.ports.output.repository.OrderRepository;
import com.food.ordering.system.order.service.domain.service.OrderDomainService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderRejectedHandler {
    private final OrderDomainService service;
    private final OrderRepository repository;
    private final PaymentRequestMessagePublisher publisher;

    public OrderRejectedHandler(OrderDomainService service, OrderRepository repository, PaymentRequestMessagePublisher publisher) {
        this.service = service;
        this.repository = repository;
        this.publisher = publisher;
    }

    @Transactional
    public void handleOrderRejected(RestaurantResponse response){
        Order order = repository.findById(response.getOrderId())
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found for id: " + response.getOrderId()));

        OrderCancellingEvent event = service.initCancelOrder(order, response.getFailureMessages());
        repository.save(order);
        publisher.publish(event);
    }
}
