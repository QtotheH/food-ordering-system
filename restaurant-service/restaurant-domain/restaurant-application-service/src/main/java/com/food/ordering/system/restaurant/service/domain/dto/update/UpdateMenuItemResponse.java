package com.food.ordering.system.restaurant.service.domain.dto.update;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

@Builder
@Getter
public class UpdateMenuItemResponse {
    private String name;
    private BigDecimal price;
    private int quantity;
    private String message;
}
