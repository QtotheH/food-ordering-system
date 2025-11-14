package com.food.ordering.system.order.service.domain.handler;

import com.food.ordering.system.order.service.domain.dto.create.CreateOrderCommand;
import com.food.ordering.system.order.service.domain.dto.create.CreateOrderResponse;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.event.OrderCreatedEvent;
import com.food.ordering.system.order.service.domain.mapper.OrderDataMapper;
import com.food.ordering.system.order.service.domain.outbox.model.PaymentEventMessage;
import com.food.ordering.system.order.service.domain.ports.output.repository.OrderRepository;
import com.food.ordering.system.order.service.domain.ports.output.repository.PaymentOutboxRepository;
import com.food.ordering.system.order.service.domain.service.OrderDomainService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateOrderHandler {
    private final OrderDataMapper mapper;
    private final OrderDomainService service;
    private final OrderRepository repository;
    private final PaymentOutboxRepository outboxRepository;

    public CreateOrderHandler(OrderDataMapper mapper, OrderDomainService service, OrderRepository repos, PaymentOutboxRepository outboxRepository) {
        this.mapper = mapper;
        this.service = service;
        this.repository = repos;
        this.outboxRepository = outboxRepository;
    }

    @Transactional
    public CreateOrderResponse createOrder(CreateOrderCommand createOrderCommand){
        // Map the createOrderCommand DTO to Order entity
        Order order = mapper.createOrderCommandToOrder(createOrderCommand);

        // Business Logic
        OrderCreatedEvent event = service.validateAndInitiateOrder(order);
        PaymentEventMessage message = mapper.orderEventToPaymentEventMessage(event);
        // Save to database
        repository.save(order);
        outboxRepository.save(message);

        // Return Response DTO
        return mapper.orderToCreateOrderResponse(order, "Create order successfully!");
    }
}