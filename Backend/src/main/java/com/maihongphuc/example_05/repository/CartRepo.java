package com.maihongphuc.example_05.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.maihongphuc.example_05.entity.Cart;
import com.maihongphuc.example_05.entity.User;

@Repository
public interface CartRepo extends JpaRepository<Cart, Long> {

    // ✅ Lấy cart theo email và id (dùng trong getCart)
    @Query("SELECT c FROM Cart c WHERE c.user.email = :email AND c.cartId = :cartId")
    Cart findByEmailAndCartId(String email, Long cartId);

    // ✅ Lấy cart theo email và id (tên method khác — dùng cho backward compatibility)
    @Query("SELECT c FROM Cart c WHERE c.user.email = ?1 AND c.cartId = ?2")
    Cart findCartByEmailAndCartId(String email, Long cartId);
    // ✅ Lấy cart theo userId
  @Query("SELECT c FROM Cart c WHERE c.user.userId = :userId")
    Optional<Cart> findByUserUserId(Long userId);
    // ✅ Lấy cart theo user
    Optional<Cart> findByUser(User user);
    // ✅ Lấy tất cả carts có chứa product cụ thể
    @Query("SELECT DISTINCT c FROM Cart c JOIN FETCH c.cartItems ci JOIN FETCH ci.product p WHERE p.productId = ?1")
    List<Cart> findCartsByProductId(Long productId);

    // ✅ TÌM CART THEO EMAIL
      @Query("SELECT c FROM Cart c WHERE c.user.email = :email")
    Optional<Cart> findByUserEmail(String email);
     // ✅ TÌM CART VỚI CART ITEMS
    @Query("SELECT c FROM Cart c LEFT JOIN FETCH c.cartItems WHERE c.cartId = :cartId")
    Optional<Cart> findByIdWithCartItems(Long cartId);


        @Query("SELECT c FROM Cart c JOIN FETCH c.user WHERE c.cartId = :cartId")
    Optional<Cart> findByIdWithUser(@Param("cartId") Long cartId);
}
