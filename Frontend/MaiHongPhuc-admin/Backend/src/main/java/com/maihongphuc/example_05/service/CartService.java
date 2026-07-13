package com.maihongphuc.example_05.service;

import java.util.List;
import com.maihongphuc.example_05.payloads.CartDTO;
import com.maihongphuc.example_05.payloads.CartItemDTO;
import com.maihongphuc.example_05.payloads.UserDTO;

public interface CartService {

    CartDTO addProductToCart(Long cartId, Long productId, Integer quantity);
    List<CartDTO> getAllCarts();
CartDTO getCart(String emailId);    CartDTO updateProductQuantityInCart(Long cartId, Long productId, Integer quantity);
    CartDTO updateProductFromCart(Long cartId, Long productId);
    String deleteProductFromCart(Long cartId, Long productId);
    CartDTO getCartByUserId(Long userId);
    CartDTO getCartByUserEmail(String email);
    CartDTO updateProductQuantity(Long cartId, Long productId, Integer quantity);
    String removeProductFromCart(Long cartId, Long productId);
    String clearCart(Long cartId);
    CartDTO getCartById(Long cartId);
    // Thêm vào CartService interface
UserDTO getUserByCartId(Long cartId);
   List<CartItemDTO> getCartItemsByCartId(Long cartId);

  

}
