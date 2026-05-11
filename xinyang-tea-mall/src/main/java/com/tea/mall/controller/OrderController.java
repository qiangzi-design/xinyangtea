package com.tea.mall.controller;
import com.tea.mall.dto.ApiResponse;
import com.tea.mall.dto.OrderCreateRequest;
import com.tea.mall.entity.Order;
import com.tea.mall.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    @Autowired
    private OrderService orderService;
    @PostMapping
    public ApiResponse<Order> createOrder(@RequestBody OrderCreateRequest request) {
        return ApiResponse.ok("订单创建成功", orderService.createOrder(request));
    }
    @PutMapping("/{id}/status")
    public ApiResponse<Order> updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        return ApiResponse.ok("订单状态更新成功", orderService.updateOrderStatus(id, status));
    }
    @GetMapping
    public ApiResponse<List<Order>> getAllOrders() {
        return ApiResponse.ok(orderService.getAllOrders());
    }
    @GetMapping("/user/{userId}")
    public ApiResponse<List<Order>> getOrdersByUser(@PathVariable Long userId) {
        return ApiResponse.ok(orderService.getOrdersByUser(userId));
    }
    @GetMapping("/{id}")
    public ApiResponse<Order> getOrderById(@PathVariable Long id) {
        return ApiResponse.ok(orderService.getOrderById(id));
    }
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ApiResponse.ok("订单删除成功", null);
    }
}
