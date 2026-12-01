package se.yrgo.frontend.dto;

import java.math.BigDecimal;

public record OrderItemDTO(Long id,
        Long productId,
        Integer quantity,
        BigDecimal price) {
}
