package com.tarek.spring_boot_deep_drive.repository;

import com.tarek.spring_boot_deep_drive.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OrderRepository extends JpaRepository<Order ,Long>, JpaSpecificationExecutor<Order> {
    Page<Order> findAll(Specification<Order> orderSpecification, Pageable pageable);
}
