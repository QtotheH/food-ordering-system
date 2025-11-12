package com.food.ordering.system.order.service.domain.handler.saga;

import com.food.ordering.system.order.service.domain.dto.message.PaymentResponse;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.exception.OrderNotFoundException;
import com.food.ordering.system.order.service.domain.ports.output.repository.OrderRepository;
import com.food.ordering.system.order.service.domain.service.OrderDomainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class PaymentFailedHandler {
    private final OrderRepository repository;
    private final OrderDomainService service;

    public PaymentFailedHandler(OrderRepository repository, OrderDomainService service) {
        this.repository = repository;
        this.service = service;
    }

    @Transactional
    public void handleOrderPaymentFailed(PaymentResponse response){
        // find order by order id
        Order order = repository.findById(response.getOrderId())
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found for id: " + response.getOrderId()));

        // domain service: check and update order status, then return OrderPaidEvent
        service.cancelOrder(order, response.getFailureMessage());
        repository.save(order);
    }
}
