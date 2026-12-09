package com.tarek.spring_boot_deep_drive.dto;

import java.util.List;
import java.util.Map;

public record CreateOrder(
         Long userId,
         List<OrderItemRequest> oderItems,
         String status

) {
}
