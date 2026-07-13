package com.maihongphuc.example_05.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.maihongphuc.example_05.entity.Order;

@Repository
public interface OrderRepo extends JpaRepository<Order, Long> {

    Order findByEmailAndOrderId(String email, Long cartId);
    List<Order> findAllByEmail(String emailId);
    List<Order> findByEmail(String email);
}
