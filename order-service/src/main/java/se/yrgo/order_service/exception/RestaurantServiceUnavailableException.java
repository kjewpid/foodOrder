package se.yrgo.order_service.exception;

public class RestaurantServiceUnavailableException extends RuntimeException {
    public RestaurantServiceUnavailableException(Throwable cause) {
        super("Restaurant service is unavailable", cause);
    }
}
