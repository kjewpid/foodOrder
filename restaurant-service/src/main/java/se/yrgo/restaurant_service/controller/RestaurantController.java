package se.yrgo.restaurant_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.yrgo.restaurant_service.dto.CreateRestaurantDto;
import se.yrgo.restaurant_service.dto.RestaurantDto;
import se.yrgo.restaurant_service.service.RestaurantService;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public ResponseEntity<List<RestaurantDto>> getAllRestaurants(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String cuisine) {

        return ResponseEntity.ok(
                restaurantService.getAllRestaurants(city, cuisine));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantDto> getRestaurantById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                restaurantService.getRestaurantById(id));
    }

    @PostMapping
    public ResponseEntity<RestaurantDto> createRestaurant(
            @RequestBody CreateRestaurantDto dto) {

        RestaurantDto createdRestaurant =
                restaurantService.createRestaurant(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdRestaurant);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RestaurantDto> updateRestaurant(
            @PathVariable Long id,
            @RequestBody CreateRestaurantDto dto) {

        return ResponseEntity.ok(
                restaurantService.updateRestaurant(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id) {

        restaurantService.deleteRestaurant(id);

        return ResponseEntity.noContent().build();
    }
}
