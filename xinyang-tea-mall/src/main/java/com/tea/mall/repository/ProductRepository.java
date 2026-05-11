package com.tea.mall.repository;

import com.tea.mall.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// @Repository 注解：这是专门操作数据的接口
// JpaRepository<Product, Long>：告诉 Spring 我要操作 Product 表，主键 ID 是 Long 类型
public interface ProductRepository extends JpaRepository<Product, Long> {
    // 这里面不需要写代码，Spring Data JPA 已经自带了 findAll, findById, save, deleteById 等方法
}