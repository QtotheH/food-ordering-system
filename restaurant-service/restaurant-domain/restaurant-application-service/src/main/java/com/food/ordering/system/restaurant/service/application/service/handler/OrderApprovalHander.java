package com.food.ordering.system.restaurant.service.application.service.handler;

import com.food.ordering.system.restaurant.service.application.service.dto.RestaurantApprovalReq;
import com.food.ordering.system.restaurant.service.application.service.mapper.RestaurantDataMapper;
import com.food.ordering.system.restaurant.service.application.service.port.output.repository.RestaurantRepository;
import com.food.ordering.system.restaurant.service.domain.core.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.core.event.OrderApprovalEvent;
import com.food.ordering.system.restaurant.service.domain.core.exception.RestaurantNotFoundException;
import com.food.ordering.system.restaurant.service.domain.core.service.RestaurantDomainService;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
public class OrderApprovalHander {
    private final RestaurantDataMapper mapper;
    private final RestaurantRepository repository;
    private final RestaurantDomainService restaurantDomainService;

    public OrderApprovalHander(RestaurantDataMapper mapper, RestaurantRepository repository, RestaurantDomainService restaurantDomainService) {
        this.mapper = mapper;
        this.repository = repository;
        this.restaurantDomainService = restaurantDomainService;
    }

    public OrderApprovalEvent approveOrder(RestaurantApprovalReq request) {
        // Restaurant info from request
        // This restaurantEntity entity still missing the "active" property
        Restaurant restaurantEntity = mapper.restaurantApprovalRequestToRestaurant(request);

        // Actual restaurantEntity from db
        Restaurant restaurantResult = repository
                .findRestaurantById(UUID.fromString(request.getRestaurantId()))
                .orElseThrow(
                        () -> new RestaurantNotFoundException("Restaurant with id: "+request.getRestaurantId()+" not found")
                );
        // If the code above don't throw any exception -> the restaurantEntity is actually exist
        // -> update the restaurantEntity status with the actual restaurantEntity status
        restaurantEntity.setActive(restaurantResult.isActive());

        // -> update the restaurantEntity's products with actual restaurantEntity's products
        restaurantEntity.getOrderDetail().getProducts().forEach(productInEntity ->
                restaurantResult.getOrderDetail().getProducts().forEach(productInResult -> {
                    // If the product match with database, update the product to restaurantEntity
                    if (productInResult.getId().equals(productInEntity.getId())) {
                        productInEntity.updateWithConfirmedNamePriceAndAvailability(
                                productInResult.getName(),
                                productInResult.getUnitPrice()
                                , productInResult.isAvailable()
                        );
                    }
                }));
        List<String> failureMessages = new ArrayList<String>();
        return restaurantDomainService.approveOrder(restaurantResult, failureMessages);
    }
}
