package com.tarek.spring_boot_deep_drive.repository;

import com.tarek.spring_boot_deep_drive.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order ,Long> {

}
