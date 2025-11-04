package com.food.ordering.system.order.service.domain.handler;

import com.food.ordering.system.order.service.domain.dto.create.CreateOrderCommand;
import com.food.ordering.system.order.service.domain.dto.create.CreateOrderResponse;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.event.OrderCreatedEvent;
import com.food.ordering.system.order.service.domain.mapper.OrderDataMapper;
import com.food.ordering.system.order.service.domain.ports.output.publisher.PaymentRequestMessagePublisher;
import com.food.ordering.system.order.service.domain.ports.output.repository.OrderRepository;
import com.food.ordering.system.order.service.domain.service.OrderDomainService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateOrderHandler {
    private final OrderDataMapper mapper;
    private final OrderDomainService service;
    private final OrderRepository repository;
    private final PaymentRequestMessagePublisher publisher;

    public CreateOrderHandler(OrderDataMapper mapper, OrderDomainService service, OrderRepository repos, PaymentRequestMessagePublisher publisher) {
        this.mapper = mapper;
        this.service = service;
        this.repository = repos;
        this.publisher = publisher;
    }

    @Transactional
    public CreateOrderResponse createOrder(CreateOrderCommand createOrderCommand){
        // Map the createOrderCommand DTO to Order entity
        Order order = mapper.createOrderCommandToOrder(createOrderCommand);

        // Business Logic
        OrderCreatedEvent event = service.validateAndInitiateOrder(order);
        // Save to database
        Order orderSaved = repository.save(order);
        // Publish message
        publisher.publish(event);

        // Return Response DTO
        return mapper.orderToCreateOrderResponse(orderSaved, "Create order successfully!");
    }
}