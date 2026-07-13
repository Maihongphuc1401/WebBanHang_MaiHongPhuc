package com.maihongphuc.example_05.payloads;

import com.maihongphuc.example_05.entity.Category;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long productId;
    private String productName;
    private String image;
    private String description;
    private Integer quantity;
    private double productPrice;
    private double discount;
    private double specialPrice;

    private Long categoryId;
    private String categoryName;
    private CategoryDTO category;

    // ✅ Setter để mapping tự động từ Entity sang DTO mà không lỗi
    public void setCategory(Category category) {
        if (category != null) {
            this.category = new CategoryDTO(category.getCategoryId(), category.getCategoryName(), null);
            this.categoryId = category.getCategoryId();
            this.categoryName = category.getCategoryName();
        }
    }
}
