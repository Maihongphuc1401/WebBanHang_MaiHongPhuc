package com.maihongphuc.example_05.service;

import com.maihongphuc.example_05.payloads.CategoryDTO;
import com.maihongphuc.example_05.payloads.CategoryResponse;

public interface CategoryService {

    // ✅ Dùng DTO để trao đổi dữ liệu giữa controller và service
    CategoryDTO createCategory(CategoryDTO categoryDTO);
    CategoryResponse getCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);
    CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryId);
    String deleteCategory(Long categoryId);
    CategoryDTO getCategoryById(Long categoryId);
}
