package com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.service;

import com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.entity.Product;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;

public class CriteriaBuilder {

   public static Specification<Product> build(String name, List<String> categories, BigDecimal minPrice,
                                              BigDecimal maxPrice, BigDecimal minStock , BigDecimal maxStock)
   {
       Specification<Product> specification = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

       //name
       if(name!= null && !name.isEmpty())
       {
           System.out.println("lsslsdlgsl");
           specification= specification.and(ProductionSpecification.nameContains(name));
       }

       //category
       if(categories!= null && !categories.isEmpty())
       {

           specification= specification.and(ProductionSpecification.hasCategory(categories));
       }
       //price
       if(minPrice != null && minPrice.signum()<0)
       {
           throw new IllegalArgumentException("Bad request! Minimum price Cannot be null: "+minPrice);
       }
       if(minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice)>0)
       {
           throw new IllegalArgumentException("Bad Request! Minimum price cannot be exceed maximum price");
       }


       if(minPrice!= null)
       {
           specification=  specification.and(ProductionSpecification.minPrice(minPrice));
       }
       if(maxPrice!=null && maxPrice.signum()<0)
       {
           throw new IllegalArgumentException("MaxPrice is cannot be negative");
       }

       if(maxPrice != null)
       {

           specification= specification.and(ProductionSpecification.maxPrice(maxPrice));
       }
       //stock
       if(minStock != null && minStock.signum()<0)
       {
           throw new IllegalArgumentException("Bad request! Minimum stock Cannot be negative: ");
       }
       if(maxStock!=null && maxStock.signum()<0)
       {
           throw new IllegalArgumentException("MaxStock is cannot be negative");
       }

       if(minStock != null && maxStock != null && minStock.compareTo(maxStock)>0)
       {
           throw new IllegalArgumentException("Bad Request! Minimum stock cannot be exceed maximum stock");
       }


       if(minStock!= null)
       {
           specification=  specification.and(ProductionSpecification.getterThanStock(minStock));
       }

       if(maxStock != null)
       {

           specification= specification.and(ProductionSpecification.lessThanStock(maxStock));
       }
       return specification;
   }
}
