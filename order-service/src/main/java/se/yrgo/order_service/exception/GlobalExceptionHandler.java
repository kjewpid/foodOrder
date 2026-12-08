package se.yrgo.order_service.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException exception) {
        return createResponse(HttpStatus.BAD_REQUEST, exception);
    }

    @ExceptionHandler(ProductUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleProductUnavailable(ProductUnavailableException exception) {
        return createResponse(HttpStatus.CONFLICT, exception);
    }

    @ExceptionHandler(RestaurantServiceUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleServiceUnavailable(
            RestaurantServiceUnavailableException exception) {
        return createResponse(HttpStatus.SERVICE_UNAVAILABLE, exception);
    }

    private ResponseEntity<Map<String, String>> createResponse(HttpStatus status, RuntimeException exception) {
        return ResponseEntity.status(status)
                .body(Map.of("error", exception.getMessage()));
    }
}
