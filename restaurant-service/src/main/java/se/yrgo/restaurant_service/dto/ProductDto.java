package se.yrgo.restaurant_service.dto;

import se.yrgo.restaurant_service.enums.ProductCategory;

import java.math.BigDecimal;

public record ProductDto(
        Long id,
        String name,
        String description,
        BigDecimal price,
        ProductCategory category,
        boolean available,
        Long restaurantId,
        String restaurantName
) {
}
