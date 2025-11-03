package com.food.ordering.system.restaurant.service.domain.handler;

import com.food.ordering.system.restaurant.service.domain.dto.approveOrder.OrderApprovalCommand;
import com.food.ordering.system.restaurant.service.domain.entity.MenuItem;
import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import com.food.ordering.system.restaurant.service.domain.entity.Product;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovedEvent;
import com.food.ordering.system.restaurant.service.domain.event.OrderRejectedEvent;
import com.food.ordering.system.restaurant.service.domain.exception.RestaurantDomainException;
import com.food.ordering.system.restaurant.service.domain.exception.RestaurantNotFoundException;
import com.food.ordering.system.restaurant.service.domain.mapper.OrderApprovalDataMapper;
import com.food.ordering.system.restaurant.service.domain.ports.output.MenuItemRepository;
import com.food.ordering.system.restaurant.service.domain.ports.output.repository.OrderApprovalRepository;
import com.food.ordering.system.restaurant.service.domain.ports.output.repository.RestaurantRepository;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovalEvent;
import com.food.ordering.system.restaurant.service.domain.service.RestaurantDomainService;
import lombok.extern.slf4j.Slf4j;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Slf4j
public class OrderApprovalHandler {
    private final OrderApprovalDataMapper orderApprovalDataMapper;
    private final RestaurantRepository restaurantRepository;
    private final OrderApprovalRepository orderApprovalRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderApprovalHandler(OrderApprovalDataMapper orderApprovalDataMapper, RestaurantRepository repository, OrderApprovalRepository orderApprovalRepository, RestaurantDomainService restaurantDomainService, MenuItemRepository menuItemRepository) {
        this.orderApprovalDataMapper = orderApprovalDataMapper;
        this.restaurantRepository = repository;
        this.orderApprovalRepository = orderApprovalRepository;
        this.menuItemRepository = menuItemRepository;
    }

    public OrderApprovalEvent approveOrder(OrderApprovalCommand command) {
        List<String> failureMessages = new ArrayList<>();

        //Get and validate if restaurant is active
        Restaurant restaurant = restaurantRepository
                .findRestaurantById(UUID.fromString(command.getRestaurantId()))
                .orElseThrow(
                        () -> new RestaurantNotFoundException(
                                "Restaurant with id: "+command.getRestaurantId()+" is not exist"
                        )
                );
        restaurant.validateRestaurant(failureMessages);

        //Validate if any product in orderDetail is in the restaurant's menu
        OrderApproval orderApproval = orderApprovalDataMapper.orderApprovalCommandToOrderApproval(command);
        List<MenuItem> restaurantMenu = menuItemRepository
                .findByRestaurantId(restaurant.getId())
                .orElse(Collections.emptyList());
        if (restaurantMenu.isEmpty()) {
            failureMessages.add("Restaurant menu is empty");
        }
        orderApproval.getOrderDetail().validateOrderProductsInMenu(restaurantMenu, failureMessages);

        //Set and validate
        restaurant.setOrderApproval(orderApproval);
        restaurant.validateOrder(failureMessages);

        log.info("Validating order with id: {}", restaurant.getOrderApproval().getOrderDetail().getOrderId());
        OrderApprovalEvent orderApprovalEvent;

        if (failureMessages.isEmpty()) {
            log.info("Order is approved for order id: {}", restaurant.getOrderApproval().getOrderDetail().getOrderId());
            restaurant.approveOrder();
            orderApprovalEvent = new OrderApprovedEvent(restaurant.getOrderApproval(),
                    restaurant.getId(),
                    failureMessages,
                    ZonedDateTime.now(ZoneId.of("UTC")));
        } else {
            log.warn("Order is rejected for order id: {}; because: {}",
                    restaurant.getOrderApproval().getOrderDetail().getOrderId(),
                    String.join(", ", failureMessages)
            );
            restaurant.rejectOrder();
            orderApprovalEvent = new OrderRejectedEvent(restaurant.getOrderApproval(),
                    restaurant.getId(),
                    failureMessages,
                    ZonedDateTime.now(ZoneId.of("UTC")));
        }

        orderApprovalRepository.save(restaurant.getOrderApproval());

        return orderApprovalEvent;
    }
}
