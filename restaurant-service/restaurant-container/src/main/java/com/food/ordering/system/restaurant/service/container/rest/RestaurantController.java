package com.food.ordering.system.restaurant.service.container.rest;

import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.exception.RestaurantDomainException;
import com.food.ordering.system.restaurant.service.domain.ports.input.RestaurantApplicationService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(value = "/restaurants", produces = "application/vnd.api.v1+json")
@Slf4j
public class RestaurantController {
    private final RestaurantApplicationService restaurantApplicationService;

    public RestaurantController(RestaurantApplicationService restaurantApplicationService) {
        this.restaurantApplicationService = restaurantApplicationService;
    }

    @PostMapping("/menu_item")
    public ResponseEntity<CreateMenuItemResponse> createMenuItem(@Valid @RequestBody CreateMenuItemCommand createMenuItemCommand) {
        // Log request
        log.info("Create menu item for restaurant: {}", createMenuItemCommand.getRestaurantId());
        // Delegate to use case (Input Port)
        CreateMenuItemResponse response =
                restaurantApplicationService.createMenuItem(createMenuItemCommand);

        // Return HTTP 201 Created
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/menu_item/{id}")
    public ResponseEntity<UpdateMenuItemResponse> updateMenuItem(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateMenuItemCommand updateMenuItemCommand) {

        if (!id.equals(updateMenuItemCommand.getId())) {
            log.error("Mismatch between path ID: {} and body ID: {}", id, updateMenuItemCommand.getId());
            throw new RestaurantDomainException("Mismatch between path ID: "+ id +" and body ID: "+ updateMenuItemCommand.getId());
        }

        log.info("Update menu item with id: {} for restaurant: {}",
                updateMenuItemCommand.getId(),
                updateMenuItemCommand.getRestaurantId());

        UpdateMenuItemResponse response = restaurantApplicationService.updateMenuItem(updateMenuItemCommand);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}