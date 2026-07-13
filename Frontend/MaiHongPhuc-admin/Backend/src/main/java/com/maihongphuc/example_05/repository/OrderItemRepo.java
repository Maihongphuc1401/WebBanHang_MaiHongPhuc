package com.maihongphuc.example_05.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.maihongphuc.example_05.entity.OrderItem;

@Repository
public interface OrderItemRepo extends JpaRepository<OrderItem, Long> {
 List<OrderItem> findByOrderEmail(String email);

    // ✅ Lấy các order items theo email và orderId cụ thể
    List<OrderItem> findByOrderEmailAndOrderOrderId(String email, Long orderId);

}
