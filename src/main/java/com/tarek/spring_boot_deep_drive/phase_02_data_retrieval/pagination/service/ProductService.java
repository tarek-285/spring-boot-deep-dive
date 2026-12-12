package com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.service;

import com.tarek.spring_boot_deep_drive.customExpection.ResourceNotFountException;
import com.tarek.spring_boot_deep_drive.dto.ProductDto;
import com.tarek.spring_boot_deep_drive.entity.Product;
import com.tarek.spring_boot_deep_drive.repository.ProductRepository;
import com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.validation.PageableValidator;
import com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.validation.ProductParamtoSort;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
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
    private  final Set<String> ALLOWED_SORT_FIELD= Set.of("category", "price", "stock","companyName");

//Pagination
//   public Page<ProductDto>  getProducts(int   pageNumber , int pageSize)
//   {
//      Page<ProductDto> products= productRepository.findAllProjectBy(PageRequest.of(pageNumber, pageSize));
//
//      System.out.println(products.getContent());
//
//      return products;
//   }
   //pagination + filtering
   public Slice<ProductDto> getProductByCategory(int pageNumber, int pageSize , String category)
   {
      Pageable pageable=PageRequest.of(pageNumber,pageSize );
      return productRepository.findByCategory(category, pageable);


   }

//Sorting

  public List<ProductDto> getSortedProduct(String sortBy ,String direction )
  {

     if(!ALLOWED_SORT_FIELD.contains(sortBy))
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

    PageableValidator.pageValidator(pageable, ALLOWED_SORT_FIELD);
       //pageableValidator.pageValidator(pageable);
   return productRepository.findAllProjectBy(pageable);
   }
   //Filter+ Dynamic Filter + sorting + Pagination
    public Page<ProductDto> getAllProducts(Pageable pageable,String name, List<String> categories, BigDecimal minPrice,
                                        BigDecimal maxPrice, BigDecimal minStock ,BigDecimal maxStock)
    {



     Specification<Product> specification= CriteriaBuilder.build(name,categories,minPrice,maxPrice,minStock,maxStock);
        PageableValidator.pageValidator(pageable,ALLOWED_SORT_FIELD);
        //pageableValidator.pageValidator(pageable);
        return productRepository.findBy(specification,
                q-> q.as(ProductDto.class).page(pageable));




    }


    public ProductDto getProduct(Long id) {
     return   productRepository.findProjectById(id).orElseThrow(
               ()-> new ResourceNotFountException("Product Not Found with id "+id)
       );
    }
}