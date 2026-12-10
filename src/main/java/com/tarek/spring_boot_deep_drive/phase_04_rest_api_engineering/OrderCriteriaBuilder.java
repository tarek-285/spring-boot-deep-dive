package com.tarek.spring_boot_deep_drive.phase_04_rest_api_engineering;

import com.tarek.spring_boot_deep_drive.customExpection.BadRequestException;
import com.tarek.spring_boot_deep_drive.entity.Order;
import org.aspectj.weaver.ast.Or;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;

public class OrderCriteriaBuilder {
    public static Specification<Order> build(List<Long> orderIds, List<Long> userIds, Integer minTotalProducts, Integer maxTotalProducts,
                                             BigDecimal minTotalPrice , BigDecimal maxTotalPrice)
    {

    Specification<Order> orderSpecification = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

    if(orderIds!=null)
    {
        orderSpecification= orderSpecification.and(OrderSpecification.hasOrderIds(orderIds));
    }
    if(userIds != null)
    {
        orderSpecification =orderSpecification.and(OrderSpecification.haUserIds(userIds));
    }
    if(minTotalProducts !=null && minTotalProducts<0)
    {
        throw new BadRequestException("Minimum Total product can not be negative: "+minTotalProducts);
    }
    if(maxTotalProducts != null && maxTotalProducts<0)
    {
        throw new BadRequestException("Maximum total product can not be negative: "+maxTotalProducts);
    }
    if(minTotalProducts != null && maxTotalProducts != null && minTotalProducts.compareTo(maxTotalProducts)>0)
    {
        throw new BadRequestException("Minmun total product: "+minTotalProducts+" cannot be exceed maximum total product "+maxTotalProducts);
    }

    if (minTotalProducts!=null)
    {
        orderSpecification =orderSpecification.and(OrderSpecification.hasMinTotalProduct(minTotalProducts));
    }
    if(maxTotalProducts!= null)
    {
        orderSpecification= orderSpecification.and(OrderSpecification.hasMaxTotalProduct(maxTotalProducts));
    }



    return orderSpecification;


    }

}
