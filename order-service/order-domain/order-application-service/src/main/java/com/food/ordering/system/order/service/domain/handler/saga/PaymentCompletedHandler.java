package com.food.ordering.system.order.service.domain.handler.saga;

import com.food.ordering.system.order.service.domain.dto.message.PaymentResponse;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.event.OrderPaidEvent;
import com.food.ordering.system.order.service.domain.exception.OrderNotFoundException;
import com.food.ordering.system.order.service.domain.mapper.OrderDataMapper;
import com.food.ordering.system.order.service.domain.outbox.model.RestaurantEventMessage;
import com.food.ordering.system.order.service.domain.ports.output.publisher.PaymentRequestMessagePublisher;
import com.food.ordering.system.order.service.domain.ports.output.publisher.RestaurantApproveMessagePublisher;
import com.food.ordering.system.order.service.domain.ports.output.repository.OrderRepository;
import com.food.ordering.system.order.service.domain.ports.output.repository.RestaurantOutboxRepository;
import com.food.ordering.system.order.service.domain.service.OrderDomainService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentCompletedHandler {
    private final OrderRepository repository;
    private final OrderDomainService service;
    private final RestaurantOutboxRepository outboxRepository;
    private final OrderDataMapper mapper;

    public PaymentCompletedHandler(OrderRepository repository, OrderDomainService service, RestaurantOutboxRepository outboxRepository, OrderDataMapper mapper) {
        this.repository = repository;
        this.service = service;
        this.outboxRepository = outboxRepository;
        this.mapper = mapper;
    }

    @Transactional
    public void handleOrderPaymentCompleted(PaymentResponse response){
        List<String> failureMessages = new ArrayList<>();
        // find order by order id
        Order order = repository.findById(response.getOrderId())
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found for id: " + response.getOrderId()));

        // domain service: check and update order status, then return OrderPaidEvent
        OrderPaidEvent event = service.payOrder(order);
        RestaurantEventMessage message = mapper.orderEventToRestaurantEventMessage(event);
        repository.save(order);
        outboxRepository.save(message);
    }
}
