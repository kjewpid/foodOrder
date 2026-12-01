package se.yrgo.frontend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

import se.yrgo.frontend.client.OrderClient;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final OrderClient orderClient;

    public AdminOrderController(OrderClient orderClient) {
        this.orderClient = orderClient;
    }

    @GetMapping
    public String getAllOrder(Model model) {
        model.addAttribute("orders", orderClient.getAllOrders());

        return "admin-orders";
    }

    @PostMapping("/{id}/delete")
    public String deleteOrder(@PathVariable Long id) {
        orderClient.deleteOrderByOrderId(id);
        return "redirect:/admin/orders";
    }

    @PostMapping("/{id}/status")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        orderClient.updateOrderStatus(id, status);
        return "redirect:/admin/orders";
    }
}
