package com.maihongphuc.example_05.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.maihongphuc.example_05.entity.Cart;
import com.maihongphuc.example_05.entity.CartItem;
import com.maihongphuc.example_05.entity.Order;
import com.maihongphuc.example_05.entity.OrderItem;
import com.maihongphuc.example_05.entity.Payment;
import com.maihongphuc.example_05.entity.Product;
import com.maihongphuc.example_05.exceptions.APIException;
import com.maihongphuc.example_05.exceptions.ResourceNotFoundException;
import com.maihongphuc.example_05.payloads.OrderDTO;
import com.maihongphuc.example_05.payloads.OrderItemDTO;
import com.maihongphuc.example_05.payloads.OrderResponse;
import com.maihongphuc.example_05.repository.*;
import com.maihongphuc.example_05.service.CartService;
import com.maihongphuc.example_05.service.OrderService;
// import com.maihongphuc.example_05.service.UserService;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class OrderServiceImpl implements OrderService {

    // @Autowired private UserRepo userRepo;
    @Autowired private CartRepo cartRepo;
    @Autowired private OrderRepo orderRepo;
    @Autowired private PaymentRepo paymentRepo;
    @Autowired private OrderItemRepo orderItemRepo;
    // @Autowired private CartItemRepo cartItemRepo;
    // @Autowired private ProductRepo productRepo;
    // @Autowired private UserService userService;
    @Autowired private CartService cartService;
    @Autowired private ModelMapper modelMapper;

    @Override
    public OrderDTO placeOrder(String emailId, Long cartId, String paymentMethod) {
        Cart cart = cartRepo.findCartByEmailAndCartId(emailId, cartId);
        if (cart == null) throw new ResourceNotFoundException("Cart", "cartId", cartId);

        Order order = new Order();
        order.setEmail(emailId); // ✅ field đúng trong entity
        order.setOrderDate(LocalDate.now());
        order.setTotalAmount(cart.getTotalPrice());
        order.setOrderStatus("Order Accepted");

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(paymentMethod);
        payment = paymentRepo.save(payment);

        order.setPayment(payment);
        Order savedOrder = orderRepo.save(order);

        List<CartItem> cartItems = cart.getCartItems();
        if (cartItems.isEmpty()) throw new APIException("Cart is empty!");

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setDiscount(cartItem.getDiscount());
            orderItem.setProductPrice(cartItem.getProductPrice());
            orderItem.setTotalPrice(cartItem.getTotalPrice());
            orderItem.setSpecialPrice(cartItem.getSpecialPrice());
            orderItems.add(orderItem);
        }

        orderItemRepo.saveAll(orderItems);

        cartItems.forEach(item -> {
            Product product = item.getProduct();
            product.setQuantity(product.getQuantity() - item.getQuantity());
            cartService.deleteProductFromCart(cartId, product.getProductId());
        });

        OrderDTO orderDTO = modelMapper.map(savedOrder, OrderDTO.class);
        orderDTO.setOrderItems(orderItems.stream()
                .map(oi -> modelMapper.map(oi, OrderItemDTO.class))
                .collect(Collectors.toList()));
        return orderDTO;
    }

   @Override
public List<OrderDTO> getOrdersByUser(String email) {
    // ✅ gọi đúng method trong OrderRepo
    List<Order> orders = orderRepo.findByEmail(email);

    // ✅ xử lý khi không có đơn hàng nào
    if (orders.isEmpty()) {
        throw new APIException("Không tìm thấy đơn hàng cho user có email: " + email);
    }

    // ✅ map sang DTO
    return orders.stream()
            .map(order -> modelMapper.map(order, OrderDTO.class))
            .collect(Collectors.toList());
}


    @Override
    public OrderDTO getOrder(String emailId, Long orderId) {
        Order order = orderRepo.findByEmailAndOrderId(emailId, orderId);
        if (order == null) throw new ResourceNotFoundException("Order", "orderId", orderId);
        return modelMapper.map(order, OrderDTO.class);
    }

    @Override
    public OrderResponse getAllOrders(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sort = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
        Page<Order> pageOrders = orderRepo.findAll(pageable);
        List<Order> orders = pageOrders.getContent();
        if (orders.isEmpty()) throw new APIException("No orders found!");

        List<OrderDTO> orderDTOs = orders.stream()
                .map(o -> modelMapper.map(o, OrderDTO.class))
                .collect(Collectors.toList());

        OrderResponse response = new OrderResponse();
        response.setContent(orderDTOs);
        response.setPageNumber(pageOrders.getNumber());
        response.setPageSize(pageOrders.getSize());
        response.setTotalElements(pageOrders.getTotalElements());
        response.setTotalPages(pageOrders.getTotalPages());
        response.setLastPage(pageOrders.isLast());
        return response;
    }

    @Override
    public OrderDTO updateOrderStatus(String emailId, Long orderId, String orderStatus) {
        Order order = orderRepo.findByEmailAndOrderId(emailId, orderId);
        if (order == null) throw new ResourceNotFoundException("Order", "orderId", orderId);
        order.setOrderStatus(orderStatus);
        Order updated = orderRepo.save(order);
        return modelMapper.map(updated, OrderDTO.class);
    }
}
