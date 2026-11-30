package se.yrgo.frontend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;

import se.yrgo.frontend.client.OrderClient;

@Controller
@RequestMapping("/admin")
public class AdminOrderController {

    private final OrderClient orderClient;

    public AdminOrderController(OrderClient orderClient) {
        this.orderClient = orderClient;
    }

    @GetMapping("/orders")
    public String getAllOrder(Model model) {
        model.addAttribute("orders", orderClient.getAllOrders());

        return "admin-orders";
    }

}
