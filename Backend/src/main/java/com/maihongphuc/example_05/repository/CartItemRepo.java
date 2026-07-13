package com.maihongphuc.example_05.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.maihongphuc.example_05.entity.CartItem;
import com.maihongphuc.example_05.entity.Product;

@Repository
public interface CartItemRepo extends JpaRepository<CartItem, Long> {

    // ✅ Lấy product theo productId
    @Query("SELECT ci.product FROM CartItem ci WHERE ci.product.productId = ?1")
    Product findProductById(Long productId);

    // ✅ Lấy CartItem theo productId
    @Query("SELECT ci FROM CartItem ci WHERE ci.product.productId = ?1")
    CartItem findCartItemByProductId(Long productId);

    // ✅ Lấy CartItem theo cartId và productId
    @Query("SELECT ci FROM CartItem ci WHERE ci.cart.cartId = ?1 AND ci.product.productId = ?2")
    CartItem findCartItemByProductAndCartId(Long cartId, Long productId);

    // ✅ Lấy tất cả cart items theo email user và cartId
    @Query("SELECT ci FROM CartItem ci WHERE ci.cart.user.email = ?1 AND ci.cart.cartId = ?2")
    List<CartItem> findCartItemsByEmailAndCartId(String email, Long cartId);

    // ✅ Xoá CartItem theo cartId và productId
    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.cart.cartId = ?1 AND ci.product.productId = ?2")
    void deleteCartItemByProductAndCartId(Long cartId, Long productId);
     @Query("SELECT ci FROM CartItem ci WHERE ci.cart.cartId = :cartId AND ci.product.productId = :productId")
    Optional<CartItem> findByCartIdAndProductId(Long cartId, Long productId);

    // ✅ XÓA CART ITEM THEO CART VÀ PRODUCT
    @Query("DELETE FROM CartItem ci WHERE ci.cart.cartId = :cartId AND ci.product.productId = :productId")
    void deleteByCartIdAndProductId(Long cartId, Long productId);
}
