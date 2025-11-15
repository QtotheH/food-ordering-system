package com.food.ordering.system.exception;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.ZonedDateTime;

@Data
@AllArgsConstructor
public class ErrorDetails {
    private ZonedDateTime timestamp;
    private String message;
    private String details;
}
