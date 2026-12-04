package com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.dto;

import java.util.List;
import java.util.Map;

public record CreateOrder(
         Long userId,
         Map<Long ,Long> cart



) {
}
