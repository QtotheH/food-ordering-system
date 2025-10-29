package com.food.ordering.system.restaurant.service.domain.core.service;

import com.food.ordering.system.restaurant.service.domain.core.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.core.event.OrderApprovalEvent;
import com.food.ordering.system.restaurant.service.domain.core.event.OrderApprovedEvent;
import com.food.ordering.system.restaurant.service.domain.core.event.OrderRejectedEvent;
import com.food.ordering.system.restaurant.service.domain.core.valueobject.OrderApprovalStatus;
import lombok.extern.slf4j.Slf4j;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

@Slf4j
public class RestaurantDomainServiceImpl implements RestaurantDomainService{
    @Override
    public OrderApprovalEvent approveOrder(Restaurant restaurant, List<String> failureMessages) {
        restaurant.initializeOrderApproval();
        restaurant.validateOrder(failureMessages);
        log.info("Validating order with id: {}", restaurant.getOrderDetail().getOrderId());

        if (failureMessages.isEmpty()) {
            log.info("Order is approved for order id: {}", restaurant.getOrderDetail().getOrderId());
            restaurant.approveOrder();
            return new OrderApprovedEvent(restaurant.getOrderApproval(),
                    restaurant.getId(),
                    failureMessages,
                    ZonedDateTime.now(ZoneId.of("UTC")));
        } else {
            log.info("Order is rejected for order id: {}", restaurant.getOrderDetail().getOrderId());
            restaurant.rejectOrder();
            return new OrderRejectedEvent(restaurant.getOrderApproval(),
                    restaurant.getId(),
                    failureMessages,
                    ZonedDateTime.now(ZoneId.of("UTC")));
        }
    }
}
