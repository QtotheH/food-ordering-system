package com.food.ordering.system.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.ZonedDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {
    // handle specific exceptions
    @ExceptionHandler(ResouceNotFoundException.class)
    public ResponseEntity<ErrorDetails> handleResourceNotFoundException(ResouceNotFoundException exception, WebRequest request){
        ErrorDetails errorDetails = new ErrorDetails(ZonedDateTime.now(), exception.getMessage(), request.getDescription(false));
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_JSON) // <- ép trả JSON
                .body(errorDetails);
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorDetails> handleDomainException(DomainException exception, WebRequest request){
        ErrorDetails errorDetails = new ErrorDetails(ZonedDateTime.now(), exception.getMessage(), request.getDescription(false));
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON) // <- ép trả JSON
                .body(errorDetails);
    }

    // handle global exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDetails> handleGlobalException(Exception exception, WebRequest request){
        ErrorDetails errorDetails = new ErrorDetails(ZonedDateTime.now(), exception.getMessage(), request.getDescription(false));
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON) // <- ép trả JSON
                .body(errorDetails);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDetails> handleValidationErrorException(MethodArgumentNotValidException exception){
        ErrorDetails errorDetails = new ErrorDetails(ZonedDateTime.now(), "Validation Error",
                exception.getBindingResult().getFieldError().getDefaultMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON) // <- ép trả JSON
                .body(errorDetails);
    }
}
