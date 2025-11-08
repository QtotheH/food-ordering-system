package com.food.ordering.system.restaurant.service.domain.handler;

import com.food.ordering.system.restaurant.service.domain.dto.message.Item;
import com.food.ordering.system.restaurant.service.domain.dto.message.OrderApprovalRequest;
import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import com.food.ordering.system.restaurant.service.domain.entity.Product;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.exception.RestaurantNotFoundException;
import com.food.ordering.system.restaurant.service.domain.mapper.RestaurantDataMapper;
import com.food.ordering.system.restaurant.service.domain.ports.input.listener.RestaurantApproveMessageListener;
import com.food.ordering.system.restaurant.service.domain.ports.output.publisher.RestaurantResponseMessagePublisher;
import com.food.ordering.system.restaurant.service.domain.ports.output.repository.OrderApprovalRepository;
import com.food.ordering.system.restaurant.service.domain.ports.output.repository.RestaurantRepository;
import com.food.ordering.system.restaurant.service.domain.event.OrderApprovalEvent;
import com.food.ordering.system.restaurant.service.domain.service.RestaurantDomainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Component
public class RestaurantApproveMessageListenerImpl implements RestaurantApproveMessageListener {
    private final ApproveOrderHandler approveOrderHandler;

    public RestaurantApproveMessageListenerImpl(ApproveOrderHandler approveOrderHandler) {
        this.approveOrderHandler = approveOrderHandler;
    }

    public void approveOrder(OrderApprovalRequest request){
        approveOrderHandler.approveOrder(request);
    }
}
