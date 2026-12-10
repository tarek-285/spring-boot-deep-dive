package com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering;

import com.tarek.spring_boot_deep_drive.entity.Order;
import org.aspectj.weaver.ast.Or;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;

public class OrderSpecification {

    public static Specification<Order> minPrice(BigDecimal minPrice)
    {
        return (root, query, criteriaBuilder) -> criteriaBuilder.greaterThanOrEqualTo(root.get("totalPrice"),minPrice);
    }
    public static Specification<Order> maxPrice(BigDecimal maxPrice)
    {
        return (root, query, criteriaBuilder) -> criteriaBuilder.lessThanOrEqualTo(root.get("totalPrice"),maxPrice);
    }

    public static Specification<Order> haUserIds(List<Long>ids)
    {
        return (root, query, criteriaBuilder) -> root.get("user").get("id").in(ids);
    }

    public static Specification<Order> hasOrderIds(List<Long> ids)
    {
        return (root, query, criteriaBuilder) -> root.get("id").in(ids);
    }

    public static Specification<Order> hasMinTotalProduct(Integer minProduct)
    {
        return (root, query, criteriaBuilder) -> criteriaBuilder.greaterThanOrEqualTo(root.get("totalProduct"),minProduct);
    }

    public static Specification<Order> hasMaxTotalProduct(Integer maxTotalProduct)
    {
        return (root, query, criteriaBuilder) -> criteriaBuilder.lessThanOrEqualTo(root.get("totalProduct"),maxTotalProduct);
    }
}

