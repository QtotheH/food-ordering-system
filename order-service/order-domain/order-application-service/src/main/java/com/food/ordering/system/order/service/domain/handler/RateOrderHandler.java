package com.food.ordering.system.order.service.domain.handler;

import com.food.ordering.system.order.service.domain.dto.rating.RateOrderCommand;
import com.food.ordering.system.order.service.domain.dto.rating.RateOrderResponse;
import com.food.ordering.system.order.service.domain.entity.Order;
import com.food.ordering.system.order.service.domain.exception.OrderDomainException;
import com.food.ordering.system.order.service.domain.exception.OrderNotFoundException;
import com.food.ordering.system.order.service.domain.mapper.OrderDataMapper;
import com.food.ordering.system.order.service.domain.ports.output.repository.OrderRepository;
import com.food.ordering.system.order.service.domain.service.OrderDomainService;
import com.food.ordering.system.order.service.domain.valueobject.OrderRating;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RateOrderHandler {
    private final OrderDataMapper mapper;
    private final OrderRepository repository;
    private final OrderDomainService service;

    public RateOrderHandler(OrderDataMapper mapper, OrderRepository repository, OrderDomainService service) {
        this.mapper = mapper;
        this.repository = repository;
        this.service = service;
    }

    @Transactional
    public RateOrderResponse rateOrder(RateOrderCommand command){
        // Find order by tracking_id
        Order order = repository.findByTrackingId(command.getTrackingId())
                .orElseThrow(()->
                        new OrderNotFoundException("Cannot find order with tracking_id" + command.getTrackingId())
                );

        // Business Logic
        OrderRating orderRating = mapper.ratingToOrderRating(command.getRating());

        service.validateAndInitiateOrderRating(order, orderRating);

        Order orderSaved = repository.save(order);

        // Return Response DTO
        return mapper.ratingToRateOrderResponse(orderSaved, "Rating successfully");
    }
}

