package se.yrgo.restaurant_service.dto;

import java.util.List;

public record RestaurantDto(
        Long id,
        String name,
        String description,
        String cuisine,
        String streetName,
        String city,
        String phoneNumber,
        String openingHours,
        List<ProductDto> products
) {
}
