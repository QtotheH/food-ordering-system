package com.food.ordering.system.restaurant.service.domain.mapper;

import com.food.ordering.system.restaurant.service.domain.dto.approveOrder.OrderApprovalCommand;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import lombok.Builder;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
@Builder
public class RestaurantDataMapper {
    public Restaurant orderApprovalCommandToRestaurant(
            OrderApprovalCommand command
    ) {

        return Restaurant.builder()
                .id(UUID.fromString(command.getRestaurantId()))
                .build();
    }
}
