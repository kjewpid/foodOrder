package se.yrgo.restaurant_service.messaging;

import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class MessageConsumer {

    @JmsListener(destination = "restaurant.created")
    public void handleRestaurantCreated(String message) {
        System.out.println("Restaurant created: " + message);
    }

    @JmsListener(destination = "restaurant.updated")
    public void handleRestaurantUpdated(String message) {
        System.out.println("Restaurant updated: " + message);
    }

    @JmsListener(destination = "restaurant.deleted")
    public void handleRestaurantDeleted(String message) {
        System.out.println("Restaurant deleted: " + message);
    }

    @JmsListener(destination = "product.created")
    public void handleProductCreated(String message) {
        System.out.println("Product created: " + message);
    }

    @JmsListener(destination = "product.updated")
    public void handleProductUpdated(String message) {
        System.out.println("Product updated: " + message);
    }

    @JmsListener(destination = "product.deleted")
    public void handleProductDeleted(String message) {
        System.out.println("Product deleted: " + message);
    }
}
