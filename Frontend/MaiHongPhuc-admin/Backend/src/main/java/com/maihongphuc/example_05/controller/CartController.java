package com.maihongphuc.example_05.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import com.maihongphuc.example_05.payloads.CartDTO;
import com.maihongphuc.example_05.payloads.CartItemDTO;
import com.maihongphuc.example_05.payloads.UserDTO;
import com.maihongphuc.example_05.service.CartService;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "E-Commerce Application")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/public/carts/add/product/{cartId}/product/{productId}/{quantity}")
    public ResponseEntity<CartDTO> addProductToCart(@PathVariable Long cartId, @PathVariable Long productId,
            @PathVariable Integer quantity) {
        CartDTO cartDTO = cartService.addProductToCart(cartId, productId, quantity);
        return new ResponseEntity<>(cartDTO, HttpStatus.CREATED);
    }

    @GetMapping("/admin/carts")
    public ResponseEntity<java.util.List<CartDTO>> getCarts() {
        java.util.List<CartDTO> cartDTOs = cartService.getAllCarts();
        return new ResponseEntity<>(cartDTOs, HttpStatus.FOUND);
    }

    @GetMapping("/public/users/{emailId}/carts/{cartId}")
    public ResponseEntity<CartDTO> getCart(@PathVariable String emailId, @PathVariable Long cartId) {
        CartDTO cartDTO = cartService.getCart(emailId);
        return new ResponseEntity<>(cartDTO, HttpStatus.FOUND);
    }

    @PutMapping("/admin/carts/{cartId}/product/{productId}/{quantity}")
    public ResponseEntity<CartDTO> updateProductQuantityInCart(@PathVariable Long cartId, @PathVariable Long productId,
            @PathVariable Integer quantity) {
        CartDTO cartDTO = cartService.updateProductQuantityInCart(cartId, productId, quantity);
        return new ResponseEntity<>(cartDTO, HttpStatus.OK);
    }

    @DeleteMapping("/admin/carts/{cartId}/product/{productId}")
    public ResponseEntity<String> deleteProductFromCart(@PathVariable Long cartId, @PathVariable Long productId) {
        String status = cartService.deleteProductFromCart(cartId, productId);
        return new ResponseEntity<>(status, HttpStatus.OK);
    }



    @GetMapping("/admin/carts/{cartId}/user")
public ResponseEntity<UserDTO> getUserByCartId(@PathVariable Long cartId) {
    UserDTO userDTO = cartService.getUserByCartId(cartId);
    return new ResponseEntity<>(userDTO, HttpStatus.FOUND);
}

@GetMapping("/admin/carts/{cartId}/items")
public ResponseEntity<List<CartItemDTO>> getCartItemsByCartId(@PathVariable Long cartId) {
    try {
        List<CartItemDTO> cartItemDTOs = cartService.getCartItemsByCartId(cartId);
        return new ResponseEntity<>(cartItemDTOs, HttpStatus.OK);
    } catch (Exception e) {
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}



// ✅ API cho frontend (lấy giỏ hàng theo userId)
@GetMapping("/public/users/{userId}/carts")
public ResponseEntity<CartDTO> getCartByUserId(@PathVariable Long userId) {
    CartDTO cartDTO = cartService.getCartByUserId(userId);
    return new ResponseEntity<>(cartDTO, HttpStatus.OK);
}


// ✅ Lấy giỏ hàng theo cartId (dành cho ShowCart / Admin)
@GetMapping("/public/carts/{cartId}")
public ResponseEntity<CartDTO> getCartById(@PathVariable Long cartId) {
    CartDTO cartDTO = cartService.getCartById(cartId);
    return new ResponseEntity<>(cartDTO, HttpStatus.OK);
}

// ✅ Lấy giỏ hàng đầy đủ theo userId (frontend ShowCart dùng)
@GetMapping("/public/users/{userId}/cart")
public ResponseEntity<CartDTO> getFullCartByUserId(@PathVariable Long userId) {
    CartDTO cartDTO = cartService.getCartByUserId(userId);
    return new ResponseEntity<>(cartDTO, HttpStatus.OK);
}


}
