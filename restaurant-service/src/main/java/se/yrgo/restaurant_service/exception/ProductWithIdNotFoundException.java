package se.yrgo.restaurant_service.exception;

public class ProductWithIdNotFoundException extends RuntimeException {
    public ProductWithIdNotFoundException(Long id) {
        super("Product with id " + id + " not found");
    }
}
