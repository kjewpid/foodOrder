package se.yrgo.restaurant_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.restaurant_service.entity.Product;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByRestaurantId(Long restaurantId);
}
