package com.food.ordering.system.order.service.domain.handler.saga;

import com.food.ordering.system.order.service.domain.dto.message.PaymentResponse;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.exception.OrderNotFoundException;
import com.food.ordering.system.order.service.domain.ports.output.repository.OrderRepository;
import com.food.ordering.system.order.service.domain.service.OrderDomainService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentCancelledHandler {
    private final OrderRepository repository;
    private final OrderDomainService service;

    public PaymentCancelledHandler(OrderRepository repository, OrderDomainService service) {
        this.repository = repository;
        this.service = service;
    }

    @Transactional
    public void handleOrderPaymentCancelled(PaymentResponse response){
        // find order by order id
        Order order = repository.findById(response.getOrderId())
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found for id: " + response.getOrderId()));

        // domain service: check and update order status, then return OrderPaidEvent
        service.cancelOrder(order, response.getFailureMessage());
        repository.save(order);
    }
}
