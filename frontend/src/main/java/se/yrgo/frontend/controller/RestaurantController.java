package se.yrgo.frontend.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import se.yrgo.frontend.client.RestaurantClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class RestaurantController {

    // Samma ordning som ProductCategory i restaurant-service
    public static final Map<String, String> CATEGORY_LABELS = new LinkedHashMap<>();

    static {
        CATEGORY_LABELS.put("STARTER", "Förrätter");
        CATEGORY_LABELS.put("MAIN_COURSE", "Huvudrätter");
        CATEGORY_LABELS.put("SIDE", "Tillbehör");
        CATEGORY_LABELS.put("DESSERT", "Efterrätter");
        CATEGORY_LABELS.put("DRINK", "Drycker");
    }

    private final RestaurantClient restaurantClient;

    public RestaurantController(RestaurantClient restaurantClient) {
        this.restaurantClient = restaurantClient;
    }

    @GetMapping("/restaurants")
    public String getAllRestaurants(Model model) {

        model.addAttribute("restaurants",
                restaurantClient.getAllRestaurants());

        return "restaurants";
    }

    @GetMapping("/restaurants/{id}")
    public String getRestaurant(@PathVariable Long id,
                                HttpServletRequest request,
                                Model model) {

        Map<String, Object> restaurant = fetchRestaurant(restaurantClient, id);

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("menu", groupByCategory(restaurant, false));
        model.addAttribute("canOrder", request.isUserInRole("USER"));
        model.addAttribute("loggedIn", request.getUserPrincipal() != null);

        return "restaurant";
    }

    static Map<String, Object> fetchRestaurant(RestaurantClient client, Long id) {
        try {
            return client.getRestaurant(id);
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Restaurangen finns inte");
        }
    }

    /**
     * Grupperar restaurangens produkter per kategori, t.ex.
     * "Förrätter" -> [...], "Huvudrätter" -> [...].
     */
    @SuppressWarnings("unchecked")
    static Map<String, List<Map<String, Object>>> groupByCategory(
            Map<String, Object> restaurant, boolean includeUnavailable) {

        Map<String, List<Map<String, Object>>> menu = new LinkedHashMap<>();

        List<Map<String, Object>> products =
                (List<Map<String, Object>>) restaurant.getOrDefault("products", List.of());

        CATEGORY_LABELS.forEach((category, label) -> {
            List<Map<String, Object>> inCategory = new ArrayList<>();

            for (Map<String, Object> product : products) {
                boolean available = Boolean.TRUE.equals(product.get("available"));

                if (category.equals(product.get("category"))
                        && (available || includeUnavailable)) {
                    inCategory.add(product);
                }
            }

            if (!inCategory.isEmpty()) {
                menu.put(label, inCategory);
            }
        });

        return menu;
    }
}
