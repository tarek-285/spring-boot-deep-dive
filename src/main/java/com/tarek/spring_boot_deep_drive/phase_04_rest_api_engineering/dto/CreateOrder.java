package com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering.dto;

import java.util.List;

public record CreateOrder(
         Long userId,
         List<OrderItemRequest> oderItems,
         String status

) {
}
