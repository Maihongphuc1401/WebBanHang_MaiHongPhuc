package com.maihongphuc.example_05.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.maihongphuc.example_05.entity.Product;
import com.maihongphuc.example_05.payloads.ProductDTO;

@Repository
public interface ProductRepo extends JpaRepository<Product, Long> {
    Page<Product> findByProductNameLike(String keyword, Pageable pageDetail);
    Page<Product> findByCategoryCategoryId(Long categoryId, Pageable pageable);
    Product save(ProductDTO product);

}
