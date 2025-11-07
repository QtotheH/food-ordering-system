package com.food.ordering.system.restaurant.service.domain.handler;

import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.entity.Product;
import com.food.ordering.system.restaurant.service.domain.entity.Restaurant;
import com.food.ordering.system.restaurant.service.domain.exception.RestaurantDomainException;
import com.food.ordering.system.restaurant.service.domain.exception.RestaurantNotFoundException;
import com.food.ordering.system.restaurant.service.domain.mapper.RestaurantDataMapper;
import com.food.ordering.system.restaurant.service.domain.ports.output.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CreateMenuItemHandler {
    private final RestaurantDataMapper mapper;
    private final RestaurantRepository repository;

    public CreateMenuItemHandler(RestaurantDataMapper mapper, RestaurantRepository repository) {
        this.mapper = mapper;
        this.repository = repository;
    }

    @Transactional
    public CreateMenuItemResponse createMenuItem(CreateMenuItemCommand command) {
        List<Product> products = mapper.menuItemsToProducts(command.getMenuItems(), command.getRestaurantId());
        Restaurant restaurant = repository.findRestaurantById(command.getRestaurantId())
                .orElseThrow(
                        ()->new RestaurantNotFoundException(
                                "Retaurant with id "+command.getRestaurantId()+" not existed"
                        )
                );

        restaurant.initializeAndValidateProduct(products);

        repository.save(restaurant);

        return mapper.restaurantToCreateMenuItemResponse(restaurant, "Create Menu Item successfully");
    }
}
