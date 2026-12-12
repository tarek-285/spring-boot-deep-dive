package com.tarek.spring_boot_deep_drive.repository;

import com.tarek.spring_boot_deep_drive.dto.ProductDto;
import com.tarek.spring_boot_deep_drive.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product,Long>, JpaSpecificationExecutor<Product> {
    @Query("""
Select new com.tarek.spring_boot_deep_drive.dto.ProductDto(
u.id,
u.name,
u.stock,
u.category,
u.companyName,
u.price
)
from Product u
"""
    )
    Page<ProductDto> findAllOnlyProduct(Pageable pageable);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
SELECT p 
from Product p 
where p.id IN :ids
""")
    List<Product> findAllProductForUpdate(@Param("ids") Collection<Long> ids);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p from Product p where p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);

    Page<ProductDto> findAllProjectBy(Pageable pageable);
    // List<ProductDto> findAllProjectBy(Pageable pageable);
    Slice<ProductDto> findByCategory(String category , Pageable pageable);
    List<ProductDto>findAllProjectBy(Sort sort);
    Optional<ProductDto> findProjectById(Long id);


}
