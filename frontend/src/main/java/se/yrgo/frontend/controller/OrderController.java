package se.yrgo.frontend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.ui.Model;

import se.yrgo.frontend.client.OrderClient;
import se.yrgo.frontend.dto.CreateOrderDTO;
import se.yrgo.frontend.dto.CreateOrderItemDTO;
import se.yrgo.frontend.dto.OrderDTO;
import se.yrgo.frontend.security.RemoteAuthenticationProvider.UserResponse;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private static final int MAX_QUANTITY = 99;

    private final OrderClient orderClient;

    public OrderController(OrderClient orderClient) {
        this.orderClient = orderClient;
    }

    @GetMapping
    public String getMyOrders(@AuthenticationPrincipal UserResponse user, Model model) {
        model.addAttribute("orders", orderClient.getOrdersByUserId(user.id()));
        return "orders";
    }

    @PostMapping
    public String createOrder(@AuthenticationPrincipal UserResponse user,
            @RequestParam Long restaurantId,
            @RequestParam List<Long> productId,
            @RequestParam List<Integer> quantity) {

        // Formuläret skickar ett antal per produkt, i samma ordning
        if (productId.size() != quantity.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        List<CreateOrderItemDTO> items = new ArrayList<>();

        for (int i = 0; i < productId.size(); i++) {
            Integer amount = quantity.get(i);

            if (amount == null || amount < 0 || amount > MAX_QUANTITY) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }

            if (amount > 0) {
                items.add(new CreateOrderItemDTO(productId.get(i), amount));
            }
        }

        if (items.isEmpty()) {
            return "redirect:/restaurants/" + restaurantId + "?empty";
        }

        try {
            orderClient.createOrder(new CreateOrderDTO(user.id(), items));
        } catch (HttpClientErrorException.Conflict exception) {
            return "redirect:/restaurants/" + restaurantId + "?unavailable";
        }

        return "redirect:/orders";
    }

    @GetMapping("/{id}")
    public String getOrderDetails(@PathVariable Long id,
            @AuthenticationPrincipal UserResponse user,
            Model model) {
        OrderDTO order = orderClient.getOrderById(id);

        if (!order.userId().equals(user.id())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        model.addAttribute("order", order);
        return "order-details";
    }
}
