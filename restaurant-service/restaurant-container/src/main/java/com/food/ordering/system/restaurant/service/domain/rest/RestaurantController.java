package com.food.ordering.system.restaurant.service.domain.rest;

import com.food.ordering.system.restaurant.service.domain.dto.approveOrder.OrderApprovalCommand;
import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.create.CreateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemCommand;
import com.food.ordering.system.restaurant.service.domain.dto.update.UpdateMenuItemResponse;
import com.food.ordering.system.restaurant.service.domain.entity.OrderApproval;
import com.food.ordering.system.restaurant.service.domain.ports.input.RestaurantApplicationService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(value = "/restaurants", produces = "application/vnd.api.v1+json")
@Slf4j

public class RestaurantController {
    @Autowired
    private final RestaurantApplicationService restaurantApplicationService;

    public RestaurantController(RestaurantApplicationService restaurantApplicationService) {
        this.restaurantApplicationService = restaurantApplicationService;
    }

    @PostMapping("/menuitem")
    public ResponseEntity<CreateMenuItemResponse> createMenuItem(@Valid @RequestBody CreateMenuItemCommand createMenuItemCommand) {
        // Log request
        log.info("Create menu item for restaurant: {}", createMenuItemCommand.getRestaurantId());
        // Delegate to use case (Input Port)
        CreateMenuItemResponse response =
                restaurantApplicationService.createMenuItem(createMenuItemCommand);
        // Log success - bước này để kiểm tra thử thui
        log.info("Menu item is created with name: {}",
                response.getName());
        // Return HTTP 201 Created
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/menuitem/{id}")
    public ResponseEntity<UpdateMenuItemResponse> updateMenuItem(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateMenuItemCommand updateMenuItemCommand) {

        if (!id.equals(updateMenuItemCommand.getId())) {
            log.error("Mismatch between path ID: {} and body ID: {}", id, updateMenuItemCommand.getId());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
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