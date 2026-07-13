package com.maihongphuc.example_05.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.maihongphuc.example_05.entity.Payment;

@Repository
public interface PaymentRepo extends JpaRepository<Payment, Long> {
}
