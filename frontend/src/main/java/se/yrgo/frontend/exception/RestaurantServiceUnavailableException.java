package se.yrgo.frontend.exception;

public class RestaurantServiceUnavailableException extends RuntimeException {
    public RestaurantServiceUnavailableException(Throwable cause) {
        super("Restaurangtjänsten är tillfälligt otillgänglig.", cause);
    }
}
