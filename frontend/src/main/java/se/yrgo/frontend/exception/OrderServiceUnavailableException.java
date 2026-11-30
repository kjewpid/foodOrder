package se.yrgo.frontend.exception;

public class OrderServiceUnavailableException extends RuntimeException {
    public OrderServiceUnavailableException(Throwable cause) {
        super("Beställningstjänsten är tillfälligt otillgänglig", cause);
    }
}
