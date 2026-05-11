package com.tea.mall.service;

import com.tea.mall.dto.OrderCreateRequest;
import com.tea.mall.entity.Order;
import com.tea.mall.entity.OrderItem;
import com.tea.mall.entity.Product;
import com.tea.mall.entity.User;
import com.tea.mall.exception.BusinessException;
import com.tea.mall.repository.OrderItemRepository;
import com.tea.mall.repository.OrderRepository;
import com.tea.mall.repository.ProductRepository;
import com.tea.mall.security.CurrentUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    // 创建订单（保存订单和明细）
    @Transactional
    public Order createOrder(OrderCreateRequest request) {
        User user = CurrentUser.get();
        if (user == null) {
            throw new BusinessException("请先登录");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BusinessException("订单商品不能为空");
        }
        if (isBlank(request.getRecipient()) || isBlank(request.getPhone()) || isBlank(request.getAddress())) {
            throw new BusinessException("收货信息不能为空");
        }

        Order order = new Order();
        order.setUserId(user.getId());
        order.setStatus("已支付");
        order.setRecipient(request.getRecipient());
        order.setPhone(request.getPhone());
        order.setAddress(request.getAddress());
        order.setMemberOrder(Boolean.TRUE.equals(user.getIsMember()));
        order.setCreatedAt(LocalDateTime.now());

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderCreateRequest.Item requestItem : request.getItems()) {
            if (requestItem.getProductId() == null || requestItem.getQuantity() == null || requestItem.getQuantity() <= 0) {
                throw new BusinessException("订单商品数量不正确");
            }
            Product product = productRepository.findById(requestItem.getProductId())
                    .orElseThrow(() -> new BusinessException("商品不存在"));
            if (product.getStock() == null || product.getStock() < requestItem.getQuantity()) {
                throw new BusinessException("商品库存不足：" + product.getName());
            }

            product.setStock(product.getStock() - requestItem.getQuantity());
            productRepository.save(product);

            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(requestItem.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setQuantity(requestItem.getQuantity());
            item.setUnitPrice(product.getPrice());
            item.setSubtotal(subtotal);
            item.setImage(product.getImage());
            orderItems.add(item);
        }

        if (Boolean.TRUE.equals(order.getMemberOrder())) {
            totalAmount = totalAmount.multiply(new BigDecimal("0.90"));
        }
        order.setTotalAmount(totalAmount);
        order.setItems(orderItems);
        return orderRepository.save(order);
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, String status) {
        validateStatus(status);
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new BusinessException("订单不存在"));
        order.setStatus(status);
        return orderRepository.save(order);
    }

    // 查询所有订单
    public List<Order> getAllOrders() {
        if (!CurrentUser.isAdmin()) {
            throw new BusinessException("没有管理员权限");
        }
        return orderRepository.findAll();
    }

    // 查询指定用户订单
    public List<Order> getOrdersByUser(Long userId) {
        if (!CurrentUser.isAdmin() && !userId.equals(CurrentUser.getUserId())) {
            throw new BusinessException("只能查看自己的订单");
        }
        return orderRepository.findByUserId(userId);
    }

    // 查询订单详情
    public Order getOrderById(Long id) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new BusinessException("订单不存在"));
        if (!CurrentUser.isAdmin() && !order.getUserId().equals(CurrentUser.getUserId())) {
            throw new BusinessException("只能查看自己的订单");
        }
        return order;
    }

    // 删除订单
    @Transactional
    public boolean deleteOrder(Long id) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new BusinessException("订单不存在"));
        if (!CurrentUser.isAdmin() && !order.getUserId().equals(CurrentUser.getUserId())) {
            throw new BusinessException("只能删除自己的订单");
        }
        orderRepository.deleteById(id);
        return true;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private void validateStatus(String status) {
        if (!List.of("未支付", "已支付", "已发货", "已完成", "已取消").contains(status)) {
            throw new BusinessException("订单状态不合法");
        }
    }
}
