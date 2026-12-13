package com.tarek.spring_boot_deep_drive.phase_03_springboot_internal.dto;

import java.math.BigDecimal;

public record OrderPlaceEvent(
        Long orderId,
        Long userId,
        BigDecimal totalPrice
) {
}
