package com.tarek.spring_boot_deep_drive.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal unitePrice,
        BigDecimal subTotal
) {
}
