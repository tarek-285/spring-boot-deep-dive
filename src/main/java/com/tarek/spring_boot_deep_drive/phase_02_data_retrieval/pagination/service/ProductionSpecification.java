package com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.service;

import com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.entity.Product;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public class ProductionSpecification {


    public static Specification<Product> hasCategory(List<String> category)
    {

         //return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("category"),category);
        return (root, query, criteriaBuilder) -> {
            return root.get("category").in(category);
        };
    }

    public static Specification<Product> minPrice(BigDecimal minPrice)
    {
        Specification<Product>  s=(root, query, criteriaBuilder) -> {
           return criteriaBuilder.greaterThanOrEqualTo(root.get("price"),minPrice);
        };
        return s;
    }
    public static Specification<Product> maxPrice(BigDecimal maxPrice)
    {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.lessThanOrEqualTo(root.get("price"),maxPrice);
        };
    }
    public static Specification<Product> nameContains(String name)
    {

        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),"%"+name.toLowerCase()+"%");
        };
    }
    public static Specification<Product> getterThanStock(BigDecimal minStock)
    {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.greaterThanOrEqualTo(root.get("stocK"),minStock);
        };

    }
    public static Specification<Product> lessThanStock(BigDecimal maxStock)
    {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.lessThanOrEqualTo(root.get("stock"),maxStock);
        };
    }
}
