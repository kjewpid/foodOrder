package se.yrgo.frontend.dto;

public record CreateOrderItemDTO(
        Long productId,
        Integer quantity) {
}
