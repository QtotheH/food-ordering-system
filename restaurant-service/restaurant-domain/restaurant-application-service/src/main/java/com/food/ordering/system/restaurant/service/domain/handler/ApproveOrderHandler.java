package com.food.ordering.system.restaurant.service.domain.handler;

import com.food.ordering.system.restaurant.service.domain.dto.message.OrderApprovalRequest;
import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovalEvent;
import com.food.ordering.system.restaurant.service.domain.mapper.RestaurantDataMapper;
import com.food.ordering.system.restaurant.service.domain.ports.output.publisher.RestaurantResponseMessagePublisher;
import com.food.ordering.system.restaurant.service.domain.ports.output.repository.OrderApprovalRepository;
import com.food.ordering.system.restaurant.service.domain.ports.output.repository.RestaurantRepository;
import com.food.ordering.system.restaurant.service.domain.service.RestaurantDomainService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ApproveOrderHandler {
    private final RestaurantDataMapper mapper;
    private final RestaurantRepository restaurantRepository;
    private final OrderApprovalRepository orderApprovalRepository;
    private final RestaurantDomainService service;
    private final RestaurantResponseMessagePublisher publisher;


    public ApproveOrderHandler(RestaurantDataMapper mapper, RestaurantRepository restaurantRepository, OrderApprovalRepository orderApprovalRepository, RestaurantDomainService service, RestaurantResponseMessagePublisher publisher) {
        this.mapper = mapper;
        this.restaurantRepository = restaurantRepository;
        this.orderApprovalRepository = orderApprovalRepository;
        this.service = service;
        this.publisher = publisher;
    }

    @Transactional
    public void approveOrder(OrderApprovalRequest request){
        OrderApproval orderApproval = mapper.orderApprovalRequestToOrderApproval(request);

        // validate if restaurant exists
        Optional<Restaurant> restaurant = restaurantRepository.findRestaurantById(request.getRestaurantId());

        // DTO -> Entity

        List<String> failureMessages = new ArrayList<>();

        // validate order items and initiate order approval
        OrderApprovalEvent event = service.validateAndInitiateOrderApproval(orderApproval, restaurant, failureMessages);

        // persist to database
        persistDb(orderApproval, restaurant, failureMessages);

        publisher.publish(event);
    }

    private void persistDb(OrderApproval orderApproval, Optional<Restaurant> restaurant, List<String> failureMessages){
        orderApprovalRepository.save(orderApproval);
        if(restaurant.isPresent() && failureMessages.isEmpty())
            restaurantRepository.save(restaurant.get());
    }
}
