package se.yrgo.restaurant_service.dto;

public record CreateRestaurantDto(
        String name,
        String description,
        String cuisine,
        String streetName,
        String city,
        String phoneNumber,
        String openingHours
) {
}
