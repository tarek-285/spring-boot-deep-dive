package com.tarek.spring_boot_deep_drive.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long userId,
        Long orderId,
        String status,
        Integer totaProduct,
        BigDecimal total,
        List<OrderItemResponse> orderItemResponeList,
        LocalDateTime createdAt

) {
}
