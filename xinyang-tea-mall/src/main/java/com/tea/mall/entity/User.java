package com.tea.mall.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "users") // 对应数据库表
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;             // 用户ID

    @Column(nullable = false, unique = true)
    private String username;     // 用户名

    @Column(nullable = false)
    private String password;     // 密码哈希值，不再保存明文密码

    private String phone;        // 联系电话
    private String address;      // 收货地址

    private Boolean isMember = true; // 是否会员，默认 true

    @Column(nullable = false)
    private String role = "USER"; // 用户角色：USER 普通用户，ADMIN 管理员
}
