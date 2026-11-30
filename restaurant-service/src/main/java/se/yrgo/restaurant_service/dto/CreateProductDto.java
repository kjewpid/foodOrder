package se.yrgo.restaurant_service.dto;

import se.yrgo.restaurant_service.enums.ProductCategory;

import java.math.BigDecimal;

public record CreateProductDto(
        String name,
        String description,
        BigDecimal price,
        ProductCategory category,
        Boolean available
) {
}
