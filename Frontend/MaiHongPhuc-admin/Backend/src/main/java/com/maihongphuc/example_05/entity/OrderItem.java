package com.maihongphuc.example_05.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "order_items")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long orderItemId;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    private Integer quantity;
    private double discount;
    private double orderProductPrice;
    private double productPrice;
private double totalPrice;
private double specialPrice;

// Getter/Setter
public double getProductPrice() { return productPrice; }
public void setProductPrice(double productPrice) { this.productPrice = productPrice; }

public double getDiscount() { return discount; }
public void setDiscount(double discount) { this.discount = discount; }

public double getTotalPrice() { return totalPrice; }
public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

public double getSpecialPrice() { return specialPrice; }
public void setSpecialPrice(double specialPrice) { this.specialPrice = specialPrice; }

}
