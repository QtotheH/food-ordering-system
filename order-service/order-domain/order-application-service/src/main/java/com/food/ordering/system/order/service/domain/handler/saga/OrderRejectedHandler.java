package com.food.ordering.system.order.service.domain.handler.saga;

import com.food.ordering.system.order.service.domain.dto.message.RestaurantResponse;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.event.OrderCancellingEvent;
import com.food.ordering.system.order.service.domain.exception.OrderNotFoundException;
import com.food.ordering.system.order.service.domain.mapper.OrderDataMapper;
import com.food.ordering.system.order.service.domain.outbox.model.PaymentEventMessage;
import com.food.ordering.system.order.service.domain.ports.output.publisher.PaymentRequestMessagePublisher;
import com.food.ordering.system.order.service.domain.ports.output.repository.OrderRepository;
import com.food.ordering.system.order.service.domain.ports.output.repository.PaymentOutboxRepository;
import com.food.ordering.system.order.service.domain.service.OrderDomainService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderRejectedHandler {
    private final OrderDataMapper mapper;
    private final OrderDomainService service;
    private final OrderRepository repository;
    private final PaymentOutboxRepository outboxRepository;

    public OrderRejectedHandler(OrderDataMapper mapper, OrderDomainService service, OrderRepository repository, PaymentOutboxRepository outboxRepository) {
        this.mapper = mapper;
        this.service = service;
        this.repository = repository;
        this.outboxRepository = outboxRepository;
    }

    @Transactional
    public void handleOrderRejected(RestaurantResponse response){
        Order order = repository.findById(response.getOrderId())
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found for id: " + response.getOrderId()));

        OrderCancellingEvent event = service.initCancelOrder(order, response.getFailureMessages());
        PaymentEventMessage message = mapper.orderEventToPaymentEventMessage(event);

        repository.save(order);
        outboxRepository.save(message);
    }
}
