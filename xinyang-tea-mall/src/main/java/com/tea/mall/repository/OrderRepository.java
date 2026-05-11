package com.tea.mall.repository;

import com.tea.mall.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // 查询某用户所有订单
    List<Order> findByUserId(Long userId);

    // 查询指定状态订单
    List<Order> findByStatus(String status);

    // 查询某用户的指定状态订单
    List<Order> findByUserIdAndStatus(Long userId, String status);
}