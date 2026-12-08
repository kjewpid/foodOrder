package se.yrgo.order_service.exception;

public class ProductUnavailableException extends RuntimeException {
    public ProductUnavailableException(Long id) {
        super("Product with id " + id + " is not available");
    }
}
