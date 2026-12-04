package com.tarek.spring_boot_deep_drive.repository;

import com.tarek.spring_boot_deep_drive.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
