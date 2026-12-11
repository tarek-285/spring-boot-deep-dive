package com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering.dto;

public record UpdateQuantityRequest(
        Long userId,
        Integer quantity
) {
}
