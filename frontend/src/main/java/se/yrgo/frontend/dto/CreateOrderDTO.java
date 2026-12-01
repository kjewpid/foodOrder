package se.yrgo.frontend.dto;

import java.util.List;

public record CreateOrderDTO(
        Long userId,
        List<CreateOrderItemDTO> orderItems) {
}
