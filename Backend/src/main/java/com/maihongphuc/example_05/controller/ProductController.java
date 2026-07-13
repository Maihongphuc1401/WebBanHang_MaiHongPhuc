package com.maihongphuc.example_05.controller;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
// import java.nio.file.Files;
// import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import com.maihongphuc.example_05.config.AppConstants;
import com.maihongphuc.example_05.entity.Product;
import com.maihongphuc.example_05.payloads.ProductDTO;
import com.maihongphuc.example_05.payloads.ProductResponse;
import com.maihongphuc.example_05.service.FileService;
import com.maihongphuc.example_05.service.ProductService;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;


@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "E-Commerce Application")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private FileService fileService;

    // ✅ Create Product - theo đúng ProductService.addProduct(Product, Long)
    // @PostMapping("/admin/categories/{categoryId}/product")
    // public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody Product product,
    //                                                 @PathVariable Long categoryId) {
    //     ProductDTO savedProduct = productService.addProduct(product, categoryId);
    //     return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
    // }

    // ✅ Get all products
    @GetMapping("/public/products")
    public ResponseEntity<ProductResponse> getAllProducts(
            @RequestParam(value = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(value = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(value = "sortBy", defaultValue = AppConstants.SORT_PRODUCTS_BY, required = false) String sortBy,
            @RequestParam(value = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder) {
        ProductResponse response = productService.getAllProducts(pageNumber, pageSize, sortBy, sortOrder);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // ✅ Get product by category
    @GetMapping("/public/categories/{categoryId}/products")
    public ResponseEntity<ProductResponse> getProductsByCategory(@PathVariable Long categoryId,
            @RequestParam(value = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(value = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(value = "sortBy", defaultValue = AppConstants.SORT_PRODUCTS_BY, required = false) String sortBy,
            @RequestParam(value = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder) {
        ProductResponse response = productService.searchByCategory(categoryId, pageNumber, pageSize, sortBy, sortOrder);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // ✅ Search product by keyword (đúng với ProductService.searchProductByKeyword)
   @GetMapping("/public/products/search")
public ResponseEntity<ProductResponse> searchProductByKeyword(
        @RequestParam("keyword") String keyword,
        @RequestParam(value = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER) Integer pageNumber,
        @RequestParam(value = "pageSize", defaultValue = AppConstants.PAGE_SIZE) Integer pageSize,
        @RequestParam(value = "sortBy", defaultValue = AppConstants.SORT_PRODUCTS_BY) String sortBy,
        @RequestParam(value = "sortOrder", defaultValue = AppConstants.SORT_DIR) String sortOrder) {

    ProductResponse response = productService.searchProductByKeyword(keyword, pageNumber, pageSize, sortBy, sortOrder);
    return new ResponseEntity<>(response, HttpStatus.OK);
}

    // ✅ Get product image
    @GetMapping("/public/products/image/{filename}")
    public ResponseEntity<InputStreamResource> downloadImage(@PathVariable String filename)
            throws FileNotFoundException {
        InputStream resource = fileService.getResource("images", filename);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        headers.setContentDisposition(ContentDisposition.inline().filename(filename).build());
        return new ResponseEntity<>(new InputStreamResource(resource), headers, HttpStatus.OK);
    }

    // ✅ Update product image
    @PutMapping("/admin/products/{productId}/image")
    public ResponseEntity<ProductDTO> updateProductImage(@PathVariable Long productId,
            @RequestParam("image") MultipartFile image) throws IOException {
        ProductDTO updatedProduct = productService.updateProductImage(productId, image);
        return new ResponseEntity<>(updatedProduct, HttpStatus.OK);
    }

    // ✅ Update product (truyền Product, không phải ProductDTO)
    @PutMapping("/admin/products/{productId}")
    public ResponseEntity<ProductDTO> updateProduct(@RequestBody Product product,
                                                    @PathVariable Long productId) {
        ProductDTO updatedProduct = productService.updateProduct(productId, product);
        return new ResponseEntity<>(updatedProduct, HttpStatus.OK);
    }

    // ✅ Delete product
    @DeleteMapping("/admin/products/{productId}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long productId) {
        String status = productService.deleteProduct(productId);
        return new ResponseEntity<>(status, HttpStatus.OK);
    }



  @PostMapping(value = "/admin/categories/{categoryId}/products", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<ProductDTO> addProduct(
        @PathVariable Long categoryId,
        @RequestParam("productName") String productName,
        @RequestParam("description") String description,
        @RequestParam("productPrice") double productPrice,
        @RequestParam("discount") double discount,
        @RequestParam("specialPrice") double specialPrice,
        @RequestParam("quantity") int quantity,
        @RequestParam(value = "image", required = false) MultipartFile imageFile
) throws IOException {

    // 🧠 Lưu ảnh vào thư mục assets/images/product
    String imageName = "default.png";
    if (imageFile != null && !imageFile.isEmpty()) {
    String uploadDir = "src/main/resources/assets/images/product/";
    File uploadPath = new File(uploadDir);
    if (!uploadPath.exists()) uploadPath.mkdirs();

    imageName = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();

    // ✅ Cú pháp chuẩn: không cần nối chuỗi bằng "+"
    Path imagePath = Paths.get(uploadDir, imageName);

    // ✅ Dùng Files.copy() chính xác
    Files.copy(imageFile.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);
}


    // 🧩 Tạo ProductDTO như cũ
    ProductDTO product = new ProductDTO();
    product.setProductName(productName);
    product.setDescription(description);
    product.setProductPrice(productPrice);
    product.setDiscount(discount);
    product.setSpecialPrice(specialPrice);
    product.setQuantity(quantity);
    product.setImage("/assets/images/product/" + imageName);

    // ⚙️ Gọi service xử lý như cũ
    ProductDTO savedProduct = productService.addProduct(categoryId, product);
    return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
}

    // ✅ Lấy chi tiết 1 sản phẩm theo ID
@GetMapping("/public/products/{productId}")
public ResponseEntity<ProductDTO> getProductById(@PathVariable Long productId) {
    ProductDTO product = productService.getProductById(productId);
    return new ResponseEntity<>(product, HttpStatus.OK);
}

}
