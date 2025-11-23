package com.food.ordering.system.order.service.container.rest;

import com.food.ordering.system.order.service.domain.dto.create.CreateOrderCommand;
import com.food.ordering.system.order.service.domain.dto.create.CreateOrderResponse;
import com.food.ordering.system.order.service.domain.dto.history.OrderHistoryResponse;
import com.food.ordering.system.order.service.domain.dto.rating.RateOrderCommand;
import com.food.ordering.system.order.service.domain.dto.rating.RateOrderResponse;
import com.food.ordering.system.order.service.domain.dto.statistics.StatisticsResponse;
import com.food.ordering.system.order.service.domain.ports.input.OrderApplicationService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(value = "/orders", produces = "application/vnd.api.v1+json")
@Slf4j
public class OrderController {
    private final OrderApplicationService orderApplicationService;

    public OrderController(OrderApplicationService orderApplicationService) {
        this.orderApplicationService = orderApplicationService;
    }

    @PostMapping
    public ResponseEntity<CreateOrderResponse> createOrder(
            @Valid @RequestBody CreateOrderCommand createOrderCommand) {
// Log request
        log.info("Creating order for customer: {} at restaurant: {}",
                createOrderCommand.getCustomerId(),
                createOrderCommand.getRestaurantId());
// Delegate to use case (Input Port)
        CreateOrderResponse response =
                orderApplicationService.createOrder(createOrderCommand);
// Log success
        log.info("Order created with tracking id: {}",
                response.getOrderTrackingId());
// Return HTTP 201 Created
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping()
    public ResponseEntity<List<OrderHistoryResponse>> getOrderHistoryByCustomerId(
            @RequestParam UUID customerId) {

        // Log request
        log.info("Fetching order history for customer: {}", customerId);

        List<OrderHistoryResponse> historyOrder =
                orderApplicationService.getOrderHistoryByCustomerId(customerId);

        // Log success
        log.info("Found {} orders for customer: {}", historyOrder.size(), customerId);

        // Return HTTP 200 OK
        return ResponseEntity.ok(historyOrder);
    }

    @GetMapping("/statistics")
    public ResponseEntity<StatisticsResponse> getOrderStatistics() {
        // Delegate to use case (Input Port)
        StatisticsResponse statistics =
                orderApplicationService.getStatistics();

        // Log success
        log.info("Statistics fetched successfully: {}", statistics);

        // Return HTTP 200 OK
        return ResponseEntity.ok(statistics);
    }

    @PostMapping("/rate")
    public ResponseEntity<RateOrderResponse> rateOrder(
            @Valid @RequestBody RateOrderCommand rateOrderCommand) {
// Log request
        log.info("Rating order with tracking id: {}",
                rateOrderCommand.getTrackingId());
// Delegate to use case (Input Port)
        RateOrderResponse response =
                orderApplicationService.rateOrder(rateOrderCommand);
// Return HTTP 201 Rated
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

}
