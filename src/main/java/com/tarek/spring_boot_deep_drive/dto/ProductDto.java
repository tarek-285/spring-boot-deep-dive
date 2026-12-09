package com.tarek.spring_boot_deep_drive.dto;

import java.math.BigDecimal;

public record ProductDto(
        Long id,
        String name,
        Long stock,
        String category,
        String companyName,
        BigDecimal price
) {
}
