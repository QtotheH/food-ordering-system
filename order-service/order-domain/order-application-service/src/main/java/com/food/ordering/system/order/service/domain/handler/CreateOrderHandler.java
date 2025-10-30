package com.food.ordering.system.order.service.domain.handler;

import com.food.ordering.system.order.service.domain.dto.create.CreateOrderCommand;
import com.food.ordering.system.order.service.domain.dto.create.CreateOrderResponse;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.event.OrderCreatedEvent;
import com.food.ordering.system.order.service.domain.exception.OrderDomainException;
import com.food.ordering.system.order.service.domain.mapper.OrderDataMapper;
import com.food.ordering.system.order.service.domain.ports.output.publisher.OrderCreatedPublisher;
import com.food.ordering.system.order.service.domain.ports.output.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;

@Service
public class CreateOrderHandler {
    private final OrderDataMapper mapper;
    private final OrderRepository repository;
    private final OrderCreatedPublisher publisher;

    public CreateOrderHandler(OrderDataMapper mapper, OrderRepository repos, OrderCreatedPublisher publisher) {
        this.mapper = mapper;
        this.repository = repos;
        this.publisher = publisher;
    }

    public CreateOrderResponse createOrder(CreateOrderCommand createOrderCommand){
        // Map the createOrderCommand DTO to Order entity
        Order order = mapper.createOrderCommandToOrder(createOrderCommand);
        // [Optional] Call interface methods relate to database (ex: isCustomerExist())

        // Business Logic
        order.initializeAndValidateOrder();
        Order orderSaved = repository.save(order);
        if(orderSaved == null)
            throw new OrderDomainException("Order can not be saved");

        // Publish message
        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .order(order)
                .createdAt(ZonedDateTime.now())
                .build();

        publisher.publish(event);

        // Return Response DTO
        return mapper.orderToCreateOrderResponse(orderSaved, "Create order successfully!");
    }
}