package com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.service;

import com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.dto.ProductDto;
import com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.entity.Product;
import com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.repository.ProductRepository;
import com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.validation.PageableValidator;
import com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.validation.ProductParamtoSort;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class ProductService {

   private final ProductRepository productRepository;
   private final ProductParamtoSort productParamtoSort;
   private final PageableValidator pageableValidator;

   public  ProductService(ProductRepository productRepository,
                          ProductParamtoSort productParamtoSort,
                          PageableValidator pageableValidator)
   {
      this.productRepository= productRepository;
      this.productParamtoSort=productParamtoSort;
      this.pageableValidator=pageableValidator;
   }

   private  final Set<String> Allowed_SORT_FIELD= Set.of("category","price", "name" ,"stock");

//Pagination
//   public Page<ProductDto>  getProducts(int   pageNumber , int pageSize)
//   {
//      Page<ProductDto> products= productRepository.findAllProjectBy(PageRequest.of(pageNumber, pageSize));
//
//      System.out.println(products.getContent());
//
//      return products;
//   }

   public Slice<ProductDto> getProductByCategory(int pageNumber, int pageSize , String category)
   {
      Pageable pageable=PageRequest.of(pageNumber,pageSize );
      return productRepository.findByCategory(category, pageable);

   }
//Sorting

  public List<ProductDto> getSortedProduct(String sortBy ,String direction )
  {

     if(!Allowed_SORT_FIELD.contains(sortBy))
     {
        throw new IllegalArgumentException("Wrong sorted filed");
     }

      Sort sort=  direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                :Sort.by(sortBy).ascending();


     return productRepository.findAllProjectBy(sort);

  }
  // multi parameter sorting
   public List<ProductDto> getSortedProduct(List<String> sortList)
   {

      Sort sort= productParamtoSort.paramToSort(sortList);
      return productRepository.findAllProjectBy(sort);
   }
   public Page<ProductDto> getSortedProduct(Pageable pageable)
   {
    pageableValidator.pageValidator(pageable);
   return productRepository.findAllProjectBy(pageable);
   }


}