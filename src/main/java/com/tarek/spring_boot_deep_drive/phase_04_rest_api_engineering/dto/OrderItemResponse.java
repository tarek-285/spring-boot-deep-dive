package com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal unitePrice,
        BigDecimal subTotal
) {
}
