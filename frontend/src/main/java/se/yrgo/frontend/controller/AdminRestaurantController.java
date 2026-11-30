package se.yrgo.frontend.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import se.yrgo.frontend.client.RestaurantClient;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminRestaurantController {

    private final RestaurantClient restaurantClient;

    public AdminRestaurantController(RestaurantClient restaurantClient) {
        this.restaurantClient = restaurantClient;
    }

    // Restauranger

    @GetMapping("/restaurants")
    public String getAllRestaurants(Model model) {

        model.addAttribute("restaurants",
                restaurantClient.getAllRestaurants());

        return "admin-restaurants";
    }

    @GetMapping("/restaurants/{id}")
    public String getRestaurant(@PathVariable Long id, Model model) {

        Map<String, Object> restaurant =
                RestaurantController.fetchRestaurant(restaurantClient, id);

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("menu",
                RestaurantController.groupByCategory(restaurant, true));
        model.addAttribute("categories", RestaurantController.CATEGORY_LABELS);

        return "admin-restaurant";
    }

    @PostMapping("/restaurants")
    public void createRestaurant(
            @RequestParam String name,
            @RequestParam(defaultValue = "") String description,
            @RequestParam(defaultValue = "") String cuisine,
            @RequestParam(defaultValue = "") String streetName,
            @RequestParam(defaultValue = "") String city,
            @RequestParam(defaultValue = "") String phoneNumber,
            @RequestParam(defaultValue = "") String openingHours,
            HttpServletResponse response) {

        Map<String, Object> restaurant = restaurantMap(name, description,
                cuisine, streetName, city, phoneNumber, openingHours);

        try {
            restaurantClient.createRestaurant(restaurant);
            redirect(response, "/admin/restaurants");

        } catch (HttpClientErrorException exception) {
            redirect(response, "/admin/restaurants?error");
        }
    }

    @PostMapping("/restaurants/{id}/edit")
    public void editRestaurant(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam(defaultValue = "") String description,
            @RequestParam(defaultValue = "") String cuisine,
            @RequestParam(defaultValue = "") String streetName,
            @RequestParam(defaultValue = "") String city,
            @RequestParam(defaultValue = "") String phoneNumber,
            @RequestParam(defaultValue = "") String openingHours,
            HttpServletResponse response) {

        Map<String, Object> restaurant = restaurantMap(name, description,
                cuisine, streetName, city, phoneNumber, openingHours);

        try {
            restaurantClient.updateRestaurant(id, restaurant);
            redirect(response, "/admin/restaurants/" + id);

        } catch (HttpClientErrorException exception) {
            redirect(response, "/admin/restaurants/" + id + "?error");
        }
    }

    @PostMapping("/restaurants/{id}/delete")
    public void deleteRestaurant(
            @PathVariable Long id,
            HttpServletResponse response) {

        restaurantClient.deleteRestaurant(id);

        redirect(response, "/admin/restaurants");
    }

    // Produkter

    @PostMapping("/restaurants/{restaurantId}/products")
    public void createProduct(
            @PathVariable Long restaurantId,
            @RequestParam String name,
            @RequestParam(defaultValue = "") String description,
            @RequestParam BigDecimal price,
            @RequestParam String category,
            @RequestParam(defaultValue = "false") boolean available,
            HttpServletResponse response) {

        try {
            restaurantClient.createProduct(restaurantId,
                    productMap(name, description, price, category, available));
            redirect(response, "/admin/restaurants/" + restaurantId);

        } catch (HttpClientErrorException exception) {
            redirect(response, "/admin/restaurants/" + restaurantId + "?error");
        }
    }

    @PostMapping("/restaurants/{restaurantId}/products/{productId}/edit")
    public void editProduct(
            @PathVariable Long restaurantId,
            @PathVariable Long productId,
            @RequestParam String name,
            @RequestParam(defaultValue = "") String description,
            @RequestParam BigDecimal price,
            @RequestParam String category,
            @RequestParam(defaultValue = "false") boolean available,
            HttpServletResponse response) {

        try {
            restaurantClient.updateProduct(productId,
                    productMap(name, description, price, category, available));
            redirect(response, "/admin/restaurants/" + restaurantId);

        } catch (HttpClientErrorException exception) {
            redirect(response, "/admin/restaurants/" + restaurantId + "?error");
        }
    }

    @PostMapping("/restaurants/{restaurantId}/products/{productId}/delete")
    public void deleteProduct(
            @PathVariable Long restaurantId,
            @PathVariable Long productId,
            HttpServletResponse response) {

        restaurantClient.deleteProduct(productId);

        redirect(response, "/admin/restaurants/" + restaurantId);
    }

    // Help methods

    private Map<String, Object> restaurantMap(
            String name, String description, String cuisine,
            String streetName, String city, String phoneNumber,
            String openingHours) {

        Map<String, Object> restaurant = new HashMap<>();
        restaurant.put("name", name);
        restaurant.put("description", description);
        restaurant.put("cuisine", cuisine);
        restaurant.put("streetName", streetName);
        restaurant.put("city", city);
        restaurant.put("phoneNumber", phoneNumber);
        restaurant.put("openingHours", openingHours);
        return restaurant;
    }

    private Map<String, Object> productMap(
            String name, String description, BigDecimal price,
            String category, boolean available) {

        Map<String, Object> product = new HashMap<>();
        product.put("name", name);
        product.put("description", description);
        product.put("price", price);
        product.put("category", category);
        product.put("available", available);
        return product;
    }

    private void redirect(HttpServletResponse response, String location) {
        response.setStatus(303);
        response.setHeader("Location", location);
    }
}
