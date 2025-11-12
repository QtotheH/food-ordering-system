package com.food.ordering.system.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.ZonedDateTime;

@AllArgsConstructor
public class ErrorDetails {
    private ZonedDateTime timestamp;
    private String message;
    private String details;
}
