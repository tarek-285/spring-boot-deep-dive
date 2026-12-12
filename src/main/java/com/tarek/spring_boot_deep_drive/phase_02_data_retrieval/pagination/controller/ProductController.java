package com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.controller;

import com.tarek.spring_boot_deep_drive.customExpection.ResourceNotFountException;
import com.tarek.spring_boot_deep_drive.customExpection.ResponseException;
import com.tarek.spring_boot_deep_drive.dto.ProductDto;
import com.tarek.spring_boot_deep_drive.phase_02_data_retrieval.pagination.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    public ProductController(ProductService productService)
    {
        this.productService=productService;
    }

//    @GetMapping
//    public ResponseEntity<Page<ProductDto>> getAllProduct(
//            @RequestParam(defaultValue = "0") int pageNumber ,
//            @RequestParam(defaultValue = "10") int pageSize
//    ){
//        Page<ProductDto> products = productService.getProducts(pageNumber, pageSize);
//        return ResponseEntity.ok(products);
//    }
    @GetMapping("/category")
    public ResponseEntity<Slice<ProductDto>> getProductsByCategory(
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "1") int pageSize,
            @RequestParam(defaultValue = "Fruit")String category
    )
    {
        Slice<ProductDto> product = productService.getProductByCategory(pageNumber, pageSize, category);
        return ResponseEntity.ok(product);

    }
    //Sorting
    @GetMapping("/sort")
    public ResponseEntity<List<ProductDto>> getSortedProduct(
         @RequestParam(defaultValue = "price") String sortBy,
           @RequestParam(defaultValue = "asc") String direction
    )
    {
        List<ProductDto> productDtos = productService.getSortedProduct(sortBy,direction);
        return ResponseEntity.ok(productDtos);
    }
    //multiple parameter sorting
    @GetMapping("/sorted")
    public ResponseEntity<List<ProductDto>> getSortedProduct(
            @RequestParam MultiValueMap<String ,String > param
            ){
        System.out.println(param.get("sort"));
       List<ProductDto> products= productService.getSortedProduct(param.get("sort"));

       return ResponseEntity.ok(products);
    }
//Spring suggest Pageable

    @GetMapping
    public ResponseEntity<Page<ProductDto>> getAlLProducts (Pageable pageable ,
                                                            @RequestParam(required = false) String name,
                                                            @RequestParam(required = false)List<String> category,
                                                            @RequestParam(required = false)BigDecimal minPrice,
                                                            @RequestParam(required = false)BigDecimal maxPrice,
                                                            @RequestParam(required = false) BigDecimal minStock,
                                                            @RequestParam(required = false) BigDecimal maxStock)


    {

       Page<ProductDto> p = productService.getAllProducts(pageable,name,category,minPrice,maxPrice,minStock,maxStock);
        return ResponseEntity.ok(p);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProduct(@PathVariable Long id)
    {
        return ResponseEntity.ok(productService.getProduct(id));
    }






}
