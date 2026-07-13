package com.maihongphuc.example_05.service.impl;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.maihongphuc.example_05.entity.Cart;
import com.maihongphuc.example_05.entity.Category;
import com.maihongphuc.example_05.entity.Product;
import com.maihongphuc.example_05.exceptions.APIException;
import com.maihongphuc.example_05.exceptions.ResourceNotFoundException;
import com.maihongphuc.example_05.payloads.ProductDTO;
import com.maihongphuc.example_05.payloads.ProductResponse;
import com.maihongphuc.example_05.repository.CartRepo;
import com.maihongphuc.example_05.repository.CategoryRepo;
import com.maihongphuc.example_05.repository.ProductRepo;
import com.maihongphuc.example_05.service.CartService;
import com.maihongphuc.example_05.service.FileService;
import com.maihongphuc.example_05.service.ProductService;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private CategoryRepo categoryRepo;

    @Autowired
    private CartRepo cartRepo;

    @Autowired
    private CartService cartService;

    @Autowired
    private FileService fileService;

    @Autowired
    private ModelMapper modelMapper;

    @Value("${project.image}")
    private String path;

    // ============================
    // 🟢 ADD PRODUCT
    // ============================
    @Override
public ProductDTO addProduct(Long categoryId, ProductDTO productDTO) {
    Category category = categoryRepo.findById(categoryId)
            .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

    // 🔍 Kiểm tra trùng sản phẩm trong cùng danh mục
    boolean exists = category.getProducts().stream()
            .anyMatch(p -> p.getProductName().equalsIgnoreCase(productDTO.getProductName())
                    && p.getDescription().equalsIgnoreCase(productDTO.getDescription()));
    if (exists) {
        throw new APIException("Product already exists!");
    }

    // ✅ Map DTO → Entity thủ công để đảm bảo an toàn
    Product newProduct = new Product();
    newProduct.setProductName(productDTO.getProductName());
    newProduct.setImage(
            productDTO.getImage() == null || productDTO.getImage().isEmpty()
                    ? "default.png"
                    : productDTO.getImage());
    newProduct.setDescription(productDTO.getDescription());
    newProduct.setQuantity(productDTO.getQuantity() != null ? productDTO.getQuantity() : 0);
    newProduct.setProductPrice(productDTO.getProductPrice());
    newProduct.setDiscount(productDTO.getDiscount());

    // ✅ Tính giá khuyến mãi an toàn
    double discount = productDTO.getDiscount();
    double price = productDTO.getProductPrice();
    newProduct.setSpecialPrice(price - (discount * 0.01 * price));

    newProduct.setCategory(category);

    Product saved = productRepo.save(newProduct);

    // ✅ Trả DTO đầy đủ thông tin category
    ProductDTO response = modelMapper.map(saved, ProductDTO.class);
    response.setCategoryId(category.getCategoryId());
    response.setCategoryName(category.getCategoryName());
    response.setCategory(null); // tránh vòng lặp JSON

    return response;
}


    // ============================
    // 🟢 GET ALL PRODUCTS
    // ============================
    @Override
    public ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sort = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
        Page<Product> pageProducts = productRepo.findAll(pageable);
        List<Product> products = pageProducts.getContent();

        List<ProductDTO> productDTOs = products.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        ProductResponse response = new ProductResponse();
        response.setContent(productDTOs);
        response.setPageNumber(pageProducts.getNumber());
        response.setPageSize(pageProducts.getSize());
        response.setTotalElements(pageProducts.getTotalElements());
        response.setTotalPages(pageProducts.getTotalPages());
        response.setLastPage(pageProducts.isLast());

        return response;
    }

    // ============================
    // 🟢 SEARCH BY CATEGORY
    // ============================
    @Override
    public ProductResponse searchByCategory(Long categoryId, Integer pageNumber, Integer pageSize,
                                            String sortBy, String sortOrder) {
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

        Sort sort = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
        Page<Product> pageProducts = productRepo.findByCategoryCategoryId(categoryId, pageable);

        if (pageProducts.isEmpty()) {
            throw new APIException("Category " + category.getCategoryName() + " has no products!");
        }

        List<ProductDTO> productDTOs = pageProducts.getContent().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        ProductResponse response = new ProductResponse();
        response.setContent(productDTOs);
        response.setPageNumber(pageProducts.getNumber());
        response.setPageSize(pageProducts.getSize());
        response.setTotalElements(pageProducts.getTotalElements());
        response.setTotalPages(pageProducts.getTotalPages());
        response.setLastPage(pageProducts.isLast());
        return response;
    }

    // ============================
    // 🧩 MAP TO DTO (CUSTOM - FIX MODEL MAPPER ERROR)
    // ============================
    private ProductDTO toDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setProductId(product.getProductId());
        dto.setProductName(product.getProductName());
        dto.setDescription(product.getDescription());
        dto.setImage(product.getImage());
        dto.setQuantity(product.getQuantity());
        dto.setProductPrice(product.getProductPrice());
        dto.setDiscount(product.getDiscount());
        dto.setSpecialPrice(product.getSpecialPrice());

        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getCategoryId());
            dto.setCategoryName(product.getCategory().getCategoryName());
        }

        return dto;
    }

    // ============================
    // 🟢 UPDATE PRODUCT
    // ============================
    @Override
    public ProductDTO updateProduct(Long productId, Product product) {
        Product existing = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        product.setImage(existing.getImage());
        product.setCategory(existing.getCategory());
        product.setSpecialPrice(product.getProductPrice() - (product.getDiscount() * 0.01) * product.getProductPrice());

        Product saved = productRepo.save(product);
        return toDTO(saved);
    }

    // ============================
    // 🟢 UPDATE PRODUCT IMAGE
    // ============================
    @Override
    public ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException {
        Product existing = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        String fileName = fileService.uploadImage(path, image);
        existing.setImage(fileName);
        Product updated = productRepo.save(existing);
        return toDTO(updated);
    }

    // ============================
    // 🟢 DELETE PRODUCT
    // ============================
    @Override
    public String deleteProduct(Long productId) {
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        List<Cart> carts = cartRepo.findCartsByProductId(productId);
        carts.forEach(cart -> cartService.deleteProductFromCart(cart.getCartId(), productId));

        productRepo.delete(product);
        return "Product with ID " + productId + " deleted successfully!";
    }

    // ============================
    // 🟢 IMAGE HANDLER
    // ============================
    @Override
    public String uploadImage(String path, MultipartFile file) throws IOException {
        return fileService.uploadImage(path, file);
    }

    @Override
    public InputStream getResource(String path, String fileName) throws FileNotFoundException {
        return fileService.getResource(path, fileName);
    }

    // ============================
    // 🟠 UNSUPPORTED METHODS (để lại placeholder)
    // ============================
    @Override
public ProductResponse searchProductByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
    Sort sort = sortOrder.equalsIgnoreCase("asc")
            ? Sort.by(sortBy).ascending()
            : Sort.by(sortBy).descending();

    Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);

    // 🔍 Tìm kiếm linh hoạt theo tên, dùng LIKE %keyword%
    Page<Product> pageProducts = productRepo.findByProductNameLike("%" + keyword + "%", pageable);

    List<ProductDTO> productDTOs = pageProducts.getContent().stream()
            .map(this::toDTO)
            .collect(Collectors.toList());

    ProductResponse response = new ProductResponse();
    response.setContent(productDTOs);
    response.setPageNumber(pageProducts.getNumber());
    response.setPageSize(pageProducts.getSize());
    response.setTotalElements(pageProducts.getTotalElements());
    response.setTotalPages(pageProducts.getTotalPages());
    response.setLastPage(pageProducts.isLast());

    return response;
}


  

    @Override
    public ProductResponse searchProductsByKeyword(String keyword, Long categoryId, Integer pageNumber,
            Integer pageSize, String sortBy, String sortOrder) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'searchProductsByKeyword'");
    }
    @Override
public ProductDTO getProductById(Long productId) {
    Product product = productRepo.findById(productId)
        .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

    ProductDTO dto = modelMapper.map(product, ProductDTO.class);

    if (product.getCategory() != null) {
        dto.setCategoryId(product.getCategory().getCategoryId());
        dto.setCategoryName(product.getCategory().getCategoryName());
    }
    return dto;
}

}
