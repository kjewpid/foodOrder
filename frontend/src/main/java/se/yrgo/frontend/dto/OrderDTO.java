package se.yrgo.frontend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import se.yrgo.frontend.enums.OrderStatus;

public record OrderDTO(Long id,
        Long userId,
        OrderStatus status,
        LocalDateTime orderDate,
        BigDecimal totalPrice,
        List<OrderItemDTO> orderItems) {
}
