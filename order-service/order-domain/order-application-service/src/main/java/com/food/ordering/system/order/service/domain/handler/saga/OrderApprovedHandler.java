package com.food.ordering.system.order.service.domain.handler.saga;

import com.food.ordering.system.order.service.domain.dto.message.RestaurantResponse;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.exception.OrderNotFoundException;
import com.food.ordering.system.order.service.domain.ports.output.repository.OrderRepository;
import com.food.ordering.system.order.service.domain.service.OrderDomainService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderApprovedHandler {
    private final OrderDomainService service;
    private final OrderRepository repository;


    public OrderApprovedHandler(OrderDomainService service, OrderRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @Transactional
    public void handleOrderApproved(RestaurantResponse response){
        Order order = repository.findById(response.getOrderId())
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found for id: " + response.getOrderId()));

        service.completedOrder(order);
        repository.save(order);
    }
}
