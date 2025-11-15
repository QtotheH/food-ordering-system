package com.food.ordering.system.restaurant.service.domain.handler;

import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.entity.Product;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.exception.RestaurantNotFoundException;
import com.food.ordering.system.restaurant.service.domain.mapper.RestaurantDataMapper;
import com.food.ordering.system.restaurant.service.domain.ports.output.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateMenuItemHandler {
    private final RestaurantDataMapper mapper;
    private final RestaurantRepository repository;

    public UpdateMenuItemHandler(RestaurantDataMapper mapper, RestaurantRepository repository) {
        this.mapper = mapper;
        this.repository = repository;
    }

    @Transactional
    public UpdateMenuItemResponse updateMenuItem(UpdateMenuItemCommand command) {
        Restaurant restaurant = repository.findRestaurantById(command.getRestaurantId())
                .orElseThrow(
                        () -> new RestaurantNotFoundException("Cannot find restaurant with id: "+ command.getRestaurantId())
                );

        Product product = mapper.updateMenuItemCommandToProduct(command);
        restaurant.updateMenuItem(product);
        repository.save(restaurant);

        return mapper.menuItemToUpdateMenuItemResponse(product, "Update Menu Item successfully");
    }
}
