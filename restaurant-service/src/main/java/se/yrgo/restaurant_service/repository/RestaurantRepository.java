package se.yrgo.restaurant_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.restaurant_service.entity.Restaurant;

import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByCityIgnoreCase(String city);

    List<Restaurant> findByCuisineIgnoreCase(String cuisine);

    boolean existsByNameIgnoreCase(String name);
}
