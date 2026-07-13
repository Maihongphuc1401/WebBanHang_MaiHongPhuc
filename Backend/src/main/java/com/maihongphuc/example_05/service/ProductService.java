package com.maihongphuc.example_05.service;

import java.io.FileNotFoundException;
import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;
import com.maihongphuc.example_05.entity.Product;
import com.maihongphuc.example_05.payloads.ProductDTO;
import com.maihongphuc.example_05.payloads.ProductResponse;

// import jakarta.validation.Valid;

public interface ProductService {

    ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);
    ProductResponse searchProductByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);
    ProductResponse searchByCategory(Long categoryId, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);
    ProductDTO updateProduct(Long productId, Product product);
    ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException;
    String deleteProduct(Long productId);
    String uploadImage(String path, MultipartFile file) throws IOException;
    java.io.InputStream getResource(String path, String fileName) throws FileNotFoundException;
ProductResponse searchProductsByKeyword(String keyword, Long categoryId, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);
ProductDTO addProduct(Long categoryId, ProductDTO product);
ProductDTO getProductById(Long productId);



}
