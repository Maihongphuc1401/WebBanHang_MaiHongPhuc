package com.maihongphuc.example_05.payloads;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDTO {
    private Long cartItemId;
    private CartDTO cart;
    private ProductDTO product;
    private Integer quantity;
    private double discount;
    private double productPrice;
    private Double specialPrice;
    private Double totalPrice;
    private Long productId;
    private String productName;


    private String image;
    private String description;
    private String categoryName;
}
