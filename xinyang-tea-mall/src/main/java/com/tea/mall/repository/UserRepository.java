package com.tea.mall.repository;

import com.tea.mall.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // 根据用户名查询用户（登录用）
    Optional<User> findByUsername(String username);

    // 注册时用于判断用户名是否已经存在
    boolean existsByUsername(String username);
}
