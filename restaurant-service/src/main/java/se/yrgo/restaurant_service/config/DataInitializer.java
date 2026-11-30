package se.yrgo.restaurant_service.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import se.yrgo.restaurant_service.entity.Product;
import se.yrgo.restaurant_service.entity.Restaurant;
import se.yrgo.restaurant_service.enums.ProductCategory;
import se.yrgo.restaurant_service.repository.RestaurantRepository;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {
    private final RestaurantRepository restaurantRepository;

    public DataInitializer(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    @Override
    public void run(String... args) {
        if (restaurantRepository.count() > 0) {
            return;
        }

        Restaurant pizzeria = new Restaurant(
                "Pizzeria Napoli",
                "Stenugnsbakad pizza enligt napolitansk tradition",
                "Italienskt",
                "Linnégatan 12",
                "Göteborg",
                "031-123 45 67",
                "11:00-22:00");
        pizzeria.addProduct(new Product("Bruschetta", "Rostat bröd med tomat och basilika",
                new BigDecimal("69.00"), ProductCategory.STARTER, true));
        pizzeria.addProduct(new Product("Margherita", "Tomat, mozzarella, basilika",
                new BigDecimal("115.00"), ProductCategory.MAIN_COURSE, true));
        pizzeria.addProduct(new Product("Capricciosa", "Tomat, mozzarella, skinka, champinjoner",
                new BigDecimal("129.00"), ProductCategory.MAIN_COURSE, true));
        pizzeria.addProduct(new Product("Tiramisu", "Hemgjord tiramisu",
                new BigDecimal("75.00"), ProductCategory.DESSERT, true));
        pizzeria.addProduct(new Product("San Pellegrino", "33 cl",
                new BigDecimal("29.00"), ProductCategory.DRINK, true));

        Restaurant sushi = new Restaurant(
                "Sakura Sushi",
                "Färsk sushi och varma rätter",
                "Japanskt",
                "Vasagatan 5",
                "Göteborg",
                "031-765 43 21",
                "11:00-21:00");
        sushi.addProduct(new Product("Edamame", "Saltade sojabönor",
                new BigDecimal("49.00"), ProductCategory.STARTER, true));
        sushi.addProduct(new Product("Sushi 12 bitar", "Lax, tonfisk, räka och maki",
                new BigDecimal("159.00"), ProductCategory.MAIN_COURSE, true));
        sushi.addProduct(new Product("Chicken Teriyaki", "Med ris och sallad",
                new BigDecimal("135.00"), ProductCategory.MAIN_COURSE, true));
        sushi.addProduct(new Product("Misosoppa", "Tofu, sjögräs, salladslök",
                new BigDecimal("35.00"), ProductCategory.SIDE, true));
        sushi.addProduct(new Product("Grönt te", "Varmt",
                new BigDecimal("25.00"), ProductCategory.DRINK, true));

        Restaurant burger = new Restaurant(
                "Burger Corner",
                "Smashburgers och krispig pommes",
                "Amerikanskt",
                "Kungsgatan 30",
                "Stockholm",
                "08-111 22 33",
                "10:30-23:00");
        burger.addProduct(new Product("Cheeseburger", "Dubbel smash, cheddar, pickles",
                new BigDecimal("125.00"), ProductCategory.MAIN_COURSE, true));
        burger.addProduct(new Product("Veggieburger", "Halloumi, avokado, rödlök",
                new BigDecimal("119.00"), ProductCategory.MAIN_COURSE, true));
        burger.addProduct(new Product("Pommes frites", "Med aioli",
                new BigDecimal("39.00"), ProductCategory.SIDE, true));
        burger.addProduct(new Product("Milkshake", "Vanilj eller choklad",
                new BigDecimal("55.00"), ProductCategory.DRINK, true));

        restaurantRepository.save(pizzeria);
        restaurantRepository.save(sushi);
        restaurantRepository.save(burger);
    }
}
