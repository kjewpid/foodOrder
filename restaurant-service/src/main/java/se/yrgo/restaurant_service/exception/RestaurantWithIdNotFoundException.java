package se.yrgo.restaurant_service.exception;

public class RestaurantWithIdNotFoundException extends RuntimeException {
    public RestaurantWithIdNotFoundException(Long id) {
        super("Restaurant with id " + id + " not found");
    }
}
