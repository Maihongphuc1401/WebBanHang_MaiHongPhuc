package com.maihongphuc.example_05.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.maihongphuc.example_05.config.AppConstants;
import com.maihongphuc.example_05.payloads.OrderDTO;
import com.maihongphuc.example_05.payloads.OrderResponse;
import com.maihongphuc.example_05.service.OrderService;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "E-Commerce Application")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // ✅ Đặt hàng từ giỏ hàng (create order)
    @PostMapping("/public/users/{emailId}/carts/{cartId}/payments/{paymentMethod}/order")
    public ResponseEntity<OrderDTO> createOrder(
            @PathVariable String emailId,
            @PathVariable Long cartId,
            @PathVariable String paymentMethod) {
        OrderDTO order = orderService.placeOrder(emailId, cartId, paymentMethod);
        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }

    // ✅ Admin lấy toàn bộ đơn hàng (phân trang + sắp xếp)
    @GetMapping("/admin/orders")
    public ResponseEntity<OrderResponse> getAllOrders(
            @RequestParam(value = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(value = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(value = "sortBy", defaultValue = AppConstants.SORT_ORDERS_BY, required = false) String sortBy,
            @RequestParam(value = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder) {
        OrderResponse response = orderService.getAllOrders(pageNumber, pageSize, sortBy, sortOrder);
        return new ResponseEntity<>(response, HttpStatus.FOUND);
    }

    // ✅ Lấy danh sách đơn hàng của 1 user theo email
    @GetMapping("/public/users/{emailId}/orders")
    public ResponseEntity<List<OrderDTO>> getOrdersByUser(@PathVariable String emailId) {
        List<OrderDTO> orders = orderService.getOrdersByUser(emailId);
        return new ResponseEntity<>(orders, HttpStatus.FOUND);
    }

    // ✅ Lấy chi tiết 1 đơn hàng cụ thể của user
    @GetMapping("/public/users/{emailId}/orders/{orderId}")
    public ResponseEntity<OrderDTO> getOrderById(
            @PathVariable String emailId,
            @PathVariable Long orderId) {
        OrderDTO order = orderService.getOrder(emailId, orderId);
        return new ResponseEntity<>(order, HttpStatus.FOUND);
    }

    // ✅ Admin cập nhật trạng thái đơn hàng (VD: "Shipped", "Delivered")
    @PutMapping("/admin/users/{emailId}/orders/{orderId}/order-status/{orderStatus}")
    public ResponseEntity<OrderDTO> updateOrderStatus(
            @PathVariable String emailId,
            @PathVariable Long orderId,
            @PathVariable String orderStatus) {
        OrderDTO order = orderService.updateOrderStatus(emailId, orderId, orderStatus);
        return new ResponseEntity<>(order, HttpStatus.OK);
    }
}
