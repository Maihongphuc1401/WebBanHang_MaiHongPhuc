package com.maihongphuc.example_05.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

import com.maihongphuc.example_05.entity.Category;
import com.maihongphuc.example_05.entity.Product;
import com.maihongphuc.example_05.exceptions.APIException;
import com.maihongphuc.example_05.exceptions.ResourceNotFoundException;
import com.maihongphuc.example_05.payloads.CategoryDTO;
import com.maihongphuc.example_05.payloads.CategoryResponse;
import com.maihongphuc.example_05.payloads.ProductDTO;
import com.maihongphuc.example_05.repository.CategoryRepo;
import com.maihongphuc.example_05.service.CategoryService;
import com.maihongphuc.example_05.service.ProductService;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepo categoryRepo;

    @Autowired
    private ProductService productService;

    @Autowired
    private ModelMapper modelMapper;

    // ✅ Thêm mới Category
    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        Category existingCategory = categoryRepo.findByCategoryName(categoryDTO.getCategoryName());
        if (existingCategory != null) {
            throw new APIException("Category with name '" + categoryDTO.getCategoryName() + "' already exists!");
        }

        Category category = modelMapper.map(categoryDTO, Category.class);
        Category savedCategory = categoryRepo.save(category);
        return modelMapper.map(savedCategory, CategoryDTO.class);
    }

    // ✅ Lấy danh sách Category có phân trang + sắp xếp
    @Override
    public CategoryResponse getCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sort = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);

        Page<Category> pageCategories = categoryRepo.findAll(pageable);
        List<Category> categories = pageCategories.getContent();

        if (categories.isEmpty()) {
            throw new APIException("No category found!");
        }

        List<CategoryDTO> categoryDTOs = categories.stream()
                .map(category -> {
                    CategoryDTO dto = new CategoryDTO();
                    dto.setCategoryId(category.getCategoryId());
                    dto.setCategoryName(category.getCategoryName());

                    if (category.getProducts() != null) {
                        List<ProductDTO> productDTOs = category.getProducts().stream()
                                .map(product -> {
                                    ProductDTO pDto = new ProductDTO();
                                    pDto.setProductId(product.getProductId());
                                    pDto.setProductName(product.getProductName());
                                    pDto.setProductPrice(product.getProductPrice());
                                    pDto.setDescription(product.getDescription());
                                    pDto.setDiscount(product.getDiscount());
                                    pDto.setSpecialPrice(product.getSpecialPrice());
                                    pDto.setImage(product.getImage());
                                    return pDto;
                                })
                                .collect(Collectors.toList());
                        dto.setProducts(productDTOs);
                    }

                    return dto;
                })
                .collect(Collectors.toList());

        CategoryResponse response = new CategoryResponse();
        response.setContent(categoryDTOs);
        response.setPageNumber(pageCategories.getNumber());
        response.setPageSize(pageCategories.getSize());
        response.setTotalElements(pageCategories.getTotalElements());
        response.setTotalPages(pageCategories.getTotalPages());
        response.setLastPage(pageCategories.isLast());
        return response;
    }

    // ✅ Lấy Category theo ID
    @Override
    public CategoryDTO getCategoryById(Long categoryId) {
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

        CategoryDTO dto = new CategoryDTO();
        dto.setCategoryId(category.getCategoryId());
        dto.setCategoryName(category.getCategoryName());

        if (category.getProducts() != null) {
            List<ProductDTO> productDTOs = category.getProducts().stream()
                    .map(product -> {
                        ProductDTO pDto = new ProductDTO();
                        pDto.setProductId(product.getProductId());
                        pDto.setProductName(product.getProductName());
                        pDto.setProductPrice(product.getProductPrice());
                        pDto.setDescription(product.getDescription());
                        pDto.setDiscount(product.getDiscount());
                        pDto.setSpecialPrice(product.getSpecialPrice());
                        pDto.setImage(product.getImage());
                        return pDto;
                    })
                    .collect(Collectors.toList());
            dto.setProducts(productDTOs);
        }

        return dto;
    }

    // ✅ Cập nhật Category
    @Override
    public CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryId) {
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

        category.setCategoryName(categoryDTO.getCategoryName());
        Category updatedCategory = categoryRepo.save(category);

        return modelMapper.map(updatedCategory, CategoryDTO.class);
    }

    // ✅ Xóa Category + xóa toàn bộ Product bên trong
    @Override
    public String deleteCategory(Long categoryId) {
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

        List<Product> products = category.getProducts();
        if (products != null && !products.isEmpty()) {
            products.forEach(product -> productService.deleteProduct(product.getProductId()));
        }

        categoryRepo.delete(category);
        return "Category with ID " + categoryId + " deleted successfully!";
    }
    
}
