package se.yrgo.order_service.messaging;

import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import se.yrgo.order_service.service.OrderService;

@Component
public class MessageConsumer {

    private final OrderService orderService;

    public MessageConsumer(OrderService orderService) {
        this.orderService = orderService;
    }

    @JmsListener(destination = "user.deleted")
    public void handleUserDeleted(String userId) {
        orderService.deleteOrdersByUserId(Long.valueOf(userId));
    }
}
