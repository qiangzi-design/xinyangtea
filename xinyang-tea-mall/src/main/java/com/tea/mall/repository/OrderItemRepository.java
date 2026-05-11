package com.tea.mall.repository;

import com.tea.mall.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    // JPA 自动提供 save, findAll, deleteById 等方法
}