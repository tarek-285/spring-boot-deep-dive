package com.tarek.spring_boot_deep_drive.dto;

public record OrderItemRequest(
        Long productId,
        Integer quantity
) {
}
